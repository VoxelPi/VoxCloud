package net.voxelpi.voxcloud.controller.instance

import com.google.gson.FieldNamingPolicy
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import net.kyori.adventure.key.Key
import net.voxelpi.event.EventScope
import net.voxelpi.event.on
import net.voxelpi.event.post
import net.voxelpi.mclib.api.util.gsonTypeTokenOf
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategories
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityMonitor
import net.voxelpi.voxcloud.cloud.api.entity.SingletonCloudEntityTracker
import net.voxelpi.voxcloud.cloud.api.entity.event.CloudEntityMonitorEvents
import net.voxelpi.voxcloud.cloud.api.entity.event.SingletonCloudEntityTrackerEvents
import net.voxelpi.voxcloud.cloud.api.entity.property.state.MutablePropertyMapState
import net.voxelpi.voxcloud.cloud.api.entity.tag.state.MutableTagSetState
import net.voxelpi.voxcloud.cloud.api.instance.InstanceLifecycleState
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.InstanceTags
import net.voxelpi.voxcloud.cloud.api.util.KeyFilter
import net.voxelpi.voxcloud.cloud.api.util.containsAll
import net.voxelpi.voxcloud.cloud.link.protocol.controllerbound.ControllerBoundInstanceLifecycleUpdatePacket
import net.voxelpi.voxcloud.controller.ControllerApplication
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactDescriptor
import net.voxelpi.voxcloud.controller.api.event.instance.proxy.ProxyRegisterEvent
import net.voxelpi.voxcloud.controller.api.event.instance.proxy.ProxyUnregisterEvent
import net.voxelpi.voxcloud.controller.api.event.instance.server.ServerRegisterEvent
import net.voxelpi.voxcloud.controller.api.event.instance.server.ServerUnregisterEvent
import net.voxelpi.voxcloud.controller.api.instance.ControllerInstanceService
import net.voxelpi.voxcloud.controller.api.instance.InstanceDeploymentOptions
import net.voxelpi.voxcloud.controller.api.instance.proxy.ControllerProxyConfig
import net.voxelpi.voxcloud.controller.api.instance.server.ControllerServer
import net.voxelpi.voxcloud.controller.api.instance.server.ControllerServerConfig
import net.voxelpi.voxcloud.controller.api.instance.server.ControllerServerTemplate
import net.voxelpi.voxcloud.controller.api.link.ControllerCloudLink
import net.voxelpi.voxcloud.controller.api.link.registerHandler
import net.voxelpi.voxcloud.controller.instance.proxy.ControllerProxyImpl
import net.voxelpi.voxcloud.controller.instance.server.ControllerServerImpl
import net.voxelpi.voxcloud.controller.instance.server.ServerPortAllocator
import org.jetbrains.annotations.ApiStatus
import java.nio.file.Path
import java.security.SecureRandom
import java.util.Base64
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlin.io.path.bufferedReader
import kotlin.io.path.createDirectories
import kotlin.io.path.exists
import kotlin.io.path.isDirectory
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.name

class ControllerInstanceServiceImpl(
    private val application: ControllerApplication,
    private val eventScope: EventScope,
    private val link: ControllerCloudLink,
    private val templateService: ControllerInstanceTemplateService,
    private val persistentInstancesDirectory: Path,
    private val tempInstancesDirectory: Path,
) : ControllerInstanceService {

    private val creation = Mutex()
    private var closing = false

    @Volatile
    private var proxy: ControllerProxyImpl? = null
    private val servers: ConcurrentHashMap<UUID, ControllerServerImpl> = ConcurrentHashMap()

    private val serverPortAllocator = ServerPortAllocator(application.config.serverPorts)

    private lateinit var externalServerMonitor: CloudEntityMonitor
    private lateinit var externalProxyMonitor: SingletonCloudEntityTracker

    private val proxyForwardingSecret: String = generateForwardingSecret()

    suspend fun init(safeMode: Boolean) {
        val gson = GsonBuilder().apply {
            setPrettyPrinting()
            setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
        }.create()

        link.registerHandler { packet: ControllerBoundInstanceLifecycleUpdatePacket, _: CloudId ->
            updateInstanceLifecycle(packet.instanceId, packet.lifecycleState)
        }

        // Skip proxy creation if controller is in safe mode.
        if (!safeMode) {
            run {
                // Create a proxy.
                val proxy = createProxy().getOrElse {
                    logger.error(it) { "Failed to start proxy. ${it.localizedMessage}" }
                    return@run
                }
                logger.info { "Created proxy '${proxy.id}' (${proxy.id.uniqueId})" }

                // Prepare the proxy.
                proxy.prepare().getOrElse {
                    logger.error(it) { "Failed to prepare proxy ${proxy.id}" }
                    return@run
                }

                // Start the proxy.
                proxy.start().onFailure {
                    logger.error(it) { "Failed to start proxy" }
                }
            }
        }

        // Load persistent servers.
        val loadedServers: MutableList<ControllerServerConfig> = mutableListOf()
        for (serverFolder in persistentInstancesDirectory.listDirectoryEntries()) {
            try {
                // Only look at folders.
                if (!serverFolder.isDirectory()) {
                    continue
                }

                // Check if a server configuration exists in the folder.
                val serverConfigPath = serverFolder.resolve("cloud_server.json")
                if (!serverConfigPath.exists()) {
                    continue
                }

                // Parse config.
                val serverConfigResult = parseServerConfig(gson, JsonParser.parseReader(serverConfigPath.bufferedReader(Charsets.UTF_8)))
                if (serverConfigResult.isFailure) {
                    logger.error(serverConfigResult.exceptionOrNull()) { "Failed to load server config '${serverFolder.name}'" }
                    continue
                }
                val serverConfig = serverConfigResult.getOrThrow()

                loadedServers.add(serverConfig)
            } catch (exception: Exception) {
                logger.error(exception) { "Failed to load server config '${serverFolder.name}'." }
            }
        }
        logger.debug { "Loaded ${loadedServers.size} server configs: ${loadedServers.joinToString(", ", "[", "]") { it.id.name } }" }

        for (serverConfig in loadedServers) {
            try {
                val serverResult = createServer(serverConfig)
                if (serverResult.isFailure) {
                    logger.error(serverResult.exceptionOrNull()) { "Failed to create server '${serverConfig.id}'" }
                    continue
                }
                val server = serverResult.getOrThrow()
                logger.debug { "Loaded persistent server '${server.id}' (${server.id.uniqueId})" }

                // Prepare the server
                server.prepare().getOrElse {
                    logger.error(it) { "Failed to prepare server ${server.id}" }
                    continue
                }

                // Start the server if "start on load" is enabled.
                if (serverConfig.startOnLoad && !safeMode) {
                    logger.info { "Starting server '${server.id}'" }
                    server.start().onFailure {
                        logger.error(it) { "Failed to start server '${server.id}'" }
                    }
                }
            } catch (exception: Exception) {
                if (exception is CancellationException) {
                    currentCoroutineContext().ensureActive()
                }
                logger.error(exception) { "Failed to create server '${serverConfig.id}'" }
            }
        }

        externalServerMonitor = application.cloud.entityService.createEntityMonitor(
            CloudEntityCategories.SERVER,
            containsAll(InstanceTags.EXTERNAL),
            descriptor = "External Server Monitor"
        ).getOrThrow()
        externalServerMonitor.on { event: CloudEntityMonitorEvents.SelectEntity ->
            logger.info { "Registered external server \"${event.entityId.name}\"" }
        }
        externalServerMonitor.on { event: CloudEntityMonitorEvents.UnselectEntity ->
            logger.info { "Unregistered external server \"${event.entityId.name}\"" }
        }

        externalProxyMonitor = application.cloud.entityService.createEntityTracker(
            CloudEntityCategories.PROXY,
            containsAll(InstanceTags.EXTERNAL),
            descriptor = "External Proxy Monitor"
        ).getOrThrow()
        externalServerMonitor.on { event: SingletonCloudEntityTrackerEvents.StartTrackingEntity ->
            logger.info { "Registered external proxy \"${event.entity.name}\"" }
        }
        externalServerMonitor.on { event: SingletonCloudEntityTrackerEvents.StopTrackingEntity ->
            logger.info { "Unregistered external proxy \"${event.entity.name}\"" }
        }
    }

    suspend fun cleanup(): Boolean {
        creation.withLock {
            closing = true
        }

        // Stop all instances.
        var stopped = true
        for (instance in instances().values) {
            val persistent = instance is ControllerServerImpl && instance.config.persistent
            instance.cleanup(persistent).onFailure {
                logger.error(it) { "Failed to shut down ${instance.id.name}" }
                stopped = false
            }
        }

        externalServerMonitor.close()
        externalProxyMonitor.close()
        return stopped
    }

    internal fun updateInstanceLifecycle(instanceId: CloudId, lifecycleState: InstanceLifecycleState) {
        // Check if the update comes from a controller proxy.
        val proxy = this.proxy
        if (proxy != null && instanceId.qualifier == proxy.id.qualifier) {
            proxy.acceptLifecycleUpdate(lifecycleState)
            return
        }

        // Check if the update comes from a controller server.
        val server = server(instanceId)
        if (server != null) {
            server.acceptLifecycleUpdate(lifecycleState)
            return
        }

        // Check if the update comes from an external proxy.
        if (instanceId == externalProxyMonitor.entityId) {
            logger.info { "External proxy '${instanceId.name}' is now ${lifecycleState.id}" }
            return
        }

        // Check if the update comes from an external server.
        if (instanceId in externalServerMonitor.entityIds) {
            logger.info { "External server '${instanceId.name}' is now ${lifecycleState.id}" }
            return
        }

        logger.warn { "Received lifecycle update from unknown instance '${instanceId.name}'" }
    }

    override fun instance(id: CloudId): ControllerInstanceImpl? {
        val proxy = this.proxy
        if (proxy != null && id == proxy.id) {
            return proxy
        }
        return server(id)
    }

    override fun instance(uniqueId: UUID): ControllerInstanceImpl? {
        val proxy = this.proxy
        if (proxy != null && uniqueId == proxy.id.uniqueId) {
            return proxy
        }
        return server(uniqueId)
    }

    override fun instance(name: String): ControllerInstanceImpl? {
        val proxy = this.proxy
        if (proxy != null && name == proxy.id.name) {
            return proxy
        }
        return server(name)
    }

    override fun instance(base: String, index: Int): ControllerInstanceImpl? {
        return instance("$base-$index")
    }

    override fun instances(): Map<CloudId, ControllerInstanceImpl> {
        val instances = mutableMapOf<CloudId, ControllerInstanceImpl>()
        instances.putAll(servers.values.associateBy { it.id })
        val proxy = this.proxy
        if (proxy != null) {
            instances[proxy.id] = proxy
        }
        return instances
    }

    override fun instanceIds(): Set<CloudId> {
        val instances = mutableSetOf<CloudId>()
        instances.addAll(servers.values.map(ControllerServerImpl::id))
        val proxy = this.proxy
        if (proxy != null) {
            instances.add(proxy.id)
        }
        return instances
    }

    override fun instanceCount(): Int {
        return servers.size + if (proxy == null) 0 else 1
    }

    override fun proxy(): ControllerProxyImpl? {
        return proxy
    }

    override fun server(id: CloudId): ControllerServerImpl? {
        return servers[id.uniqueId]
    }

    override fun server(uniqueId: UUID): ControllerServerImpl? {
        return servers[uniqueId]
    }

    override fun server(name: String): ControllerServerImpl? {
        return servers.values.find { it.name == name }
    }

    override fun server(base: String, index: Int): ControllerServerImpl? {
        return server("$base-$index")
    }

    override fun servers(): Map<CloudId, ControllerServerImpl> {
        return servers.values.associateBy { it.id }
    }

    override fun serverIds(): Set<CloudId> {
        return servers.values.map(ControllerServerImpl::id).toSet()
    }

    override fun serverCount(): Int {
        return servers.size
    }

    override fun filterServers(tagFilter: KeyFilter): Collection<ControllerServer> {
        return servers.values.filter { it.tags.state().data in tagFilter }
    }

    override fun selectServer(tagFilter: KeyFilter): ControllerServer? {
        return servers.values.filter { it.tags.state().data in tagFilter }.randomOrNull()
    }

    @Deprecated("Use filterServers() instead for complex filters", replaceWith = ReplaceWith("filterServers()"), level = DeprecationLevel.ERROR)
    override fun findAllServers(tags: Set<Key>): Collection<ControllerServer> {
        return servers.values.filter { it.tags.containsAll(tags) }
    }

    @Deprecated("Use selectServer() instead for complex filters", replaceWith = ReplaceWith("selectServer()"), level = DeprecationLevel.ERROR)
    override fun findAnyServer(tags: Set<Key>): ControllerServer? {
        return servers.values.filter { it.tags.containsAll(tags) }.randomOrNull()
    }

    override fun externalServerIds(): Set<CloudId> {
        return externalServerMonitor.entityIds
    }

    override fun externalProxyId(): CloudId? {
        return externalProxyMonitor.entityId
    }

    suspend fun createProxy(): Result<ControllerProxyImpl> = create {
        check(proxy == null) { "Proxy already registered" }

        // Check that no other proxy exists.
        application.cloud.entityService.entity(CloudEntityCategories.PROXY)?.let { entity ->
            throw IllegalStateException("Another proxy is already registered on this cloud: '${entity.name}' (${entity.uniqueId})")
        }

        // Create configuration.
        val id = CloudId.createProxy()
        val template = templateService.proxyTemplate() ?: throw Exception("Proxy template is not configured")
        val config = ControllerProxyConfig.Template(id, template)

        // Create instance directory.
        val directory = tempInstancesDirectory.resolve(id.name)
        directory.createDirectories()

        // Get the proxy port.
        val port = application.config.port

        // Create a sub event scope for the proxy.
        val instanceEventScope = eventScope.createSubScope()

        // Create proxy instance.
        val proxy = ControllerProxyImpl.create(
            application.controller,
            instanceEventScope,
            application.cloud.entityService,
            config,
            directory,
            template.deploymentOptions,
            port,
            proxyForwardingSecret,
        ).getOrElse {
            // Cleanup resources.
            eventScope.unregister(instanceEventScope)
            throw it
        }
        this.proxy = proxy

        // Post register event.
        proxy.eventScope.post(ProxyRegisterEvent(proxy))

        proxy
    }

    override suspend fun createServer(template: ControllerServerTemplate, name: String?): Result<ControllerServerImpl> {
        // Create configuration.
        val id = if (name != null) {
            CloudId.create(name)
        } else {
            CloudId.create(template.id, nextServerTemplateIndex(template.id))
        }
        return createServer(template.createConfig(id))
    }

    suspend fun createServer(config: ControllerServerConfig): Result<ControllerServerImpl> = create {
        check(server(config.id) == null && server(config.id.name) == null) { "Server already registered" }

        // Check that no other server exists.
        application.cloud.entityService.entity(CloudEntityCategories.SERVER, config.id.name)?.let { entity ->
            throw IllegalArgumentException("Another server with the id '${config.id}' is already registered on this cloud: '${entity.name}' (${entity.uniqueId})")
        }

        // Create instance directory.
        val directory = (if (config.persistent) persistentInstancesDirectory else tempInstancesDirectory).resolve(config.id.name)
        directory.createDirectories()

        // Get an unused port.
        val port = serverPortAllocator.allocatePort() ?: run {
            throw Exception("Unable to allocate a free server port")
        }

        // Create a sub event scope for the server.
        val instanceEventScope = eventScope.createSubScope()

        // Create server instance.
        val server = ControllerServerImpl.create(
            application.controller,
            instanceEventScope,
            application.cloud.entityService,
            config,
            directory,
            config.deployment,
            port,
            proxyForwardingSecret,
        ).getOrElse {
            // Cleanup resources.
            eventScope.unregister(instanceEventScope)
            serverPortAllocator.freePort(port)
            throw it
        }
        servers[server.id.uniqueId] = server

        // Post register event.
        server.eventScope.post(ServerRegisterEvent(server))

        server
    }

    private suspend fun <T> create(block: suspend () -> T): Result<T> = creation.withLock {
        runCatching {
            check(!closing) { "Instance service is shutting down" }
            block()
        }
    }

    @ApiStatus.Internal
    internal fun handleProxyDelete(instance: ControllerProxyImpl) {
        if (proxy === instance) {
            // Unregister the proxy.
            proxy = null

            // Post unregister event.
            instance.eventScope.post(ProxyUnregisterEvent(instance))

            // Unregister the event scope after that, so that the event still reaches both the controller and the removed instance.
            eventScope.unregister(instance.eventScope)
        }
    }

    @ApiStatus.Internal
    internal fun handleServerDelete(server: ControllerServerImpl) {
        if (servers.remove(server.id.uniqueId, server)) {
            serverPortAllocator.freePort(server.port)
        }

        // Post unregister event.
        server.eventScope.post(ServerUnregisterEvent(server))

        // Unregister the event scope after that, so that the event still reaches both the controller and the removed instance.
        eventScope.unregister(server.eventScope)
    }

    fun nextServerTemplateIndex(templateId: String): Int {
        val usedIds = servers.values
            .asSequence()
            .map(ControllerServerImpl::id)
            .filterIsInstance<CloudId.Indexed>()
            .filter { it.base == templateId }
            .map(CloudId.Indexed::index)
            .toSet()

        val ids = (1..(usedIds.size + 1)).toSet()
        val freeIds = ids - usedIds
        return freeIds.min()
    }

    fun nextServerTemplateIndices(templateId: String, amount: Int): List<Int> {
        val usedIds = servers.values
            .asSequence()
            .map(ControllerServerImpl::id)
            .filterIsInstance<CloudId.Indexed>()
            .filter { it.base == templateId }
            .map(CloudId.Indexed::index)
            .toSet()

        val ids = (1..(usedIds.size + amount)).toSet()
        val freeIds = ids - usedIds
        return freeIds.sorted().take(amount)
    }

    private fun parseServerConfig(gson: Gson, json: JsonElement): Result<ControllerServerConfig> = runCatching {
        require(json is JsonObject) { "Server config must be a json object" }

        val id = CloudId.fromName(json["id"].asString)
        if (json.has("template")) {
            val templateId = json["template"].asString
            val template = templateService.serverTemplate(templateId) ?: throw Exception("Unknown template '$templateId'")

            val startOnLoadOverride = json["start_on_load"]?.asBoolean

            return@runCatching ControllerServerConfig.Template(
                id,
                template,
                true,
                startOnLoadOverride,
            )
        } else {
            val platform = json["platform"]?.asString?.let(InstancePlatform.Server::fromId)
                ?: throw IllegalStateException("Server template is missing a valid server platform definition.")

            val properties = MutablePropertyMapState.fromJson(json["properties"]?.asJsonObject ?: JsonObject())
            properties.removeEphemeralProperties()
            val tags = MutableTagSetState(json["tags"]?.asJsonArray?.map { Key.key(it.asString) }?.toMutableSet() ?: mutableSetOf())
            tags.removeEphemeralTags()
            val startOnLoad = json["start_on_load"]?.asBoolean == true

            val application = gson.fromJson(json["application"], ArtifactDescriptor::class.java)

            val addonsConfigName = if (json.has("plugins")) {
                "plugins"
            } else if (json.has("mods")) {
                "mods"
            } else {
                null
            }
            val addons = addonsConfigName?.let { addonsConfigName ->
                gson.fromJson(json[addonsConfigName], gsonTypeTokenOf<Map<String, String>>())
                    .map { (artifact, tag) -> ArtifactDescriptor(artifact, tag) }
            } ?: emptyList()

            val includes = json["includes"].asJsonArray.map { it.asString }

            val deploymentOptions = gson.fromJson(json["deployment"], InstanceDeploymentOptions::class.java)

            return@runCatching ControllerServerConfig.Standalone(
                id,
                platform,
                properties,
                tags,
                true,
                startOnLoad,
                application,
                addons,
                includes,
                deploymentOptions,
            )
        }
    }

    private fun generateForwardingSecret(): String {
        val bytes = ByteArray(32)
        SecureRandom().nextBytes(bytes)
        return Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(bytes)
    }

    companion object {
        private val logger = KotlinLogging.logger {}
    }
}
