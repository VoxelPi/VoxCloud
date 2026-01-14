package net.voxelpi.voxcloud.controller.instance

import com.google.gson.FieldNamingPolicy
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import net.kyori.adventure.key.Key
import net.voxelpi.mclib.api.util.gsonTypeTokenOf
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.property.state.MutablePropertyMapState
import net.voxelpi.voxcloud.cloud.api.entity.tag.state.MutableTagSetState
import net.voxelpi.voxcloud.cloud.api.instance.InstanceLifecycleState
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.InstanceProperties
import net.voxelpi.voxcloud.cloud.api.instance.InstanceTags
import net.voxelpi.voxcloud.cloud.link.protocol.controllerbound.ControllerBoundInstanceLifecycleUpdatePacket
import net.voxelpi.voxcloud.cloud.link.protocol.proxybound.ProxyBoundRegisterMultipleServersPacket
import net.voxelpi.voxcloud.cloud.link.protocol.proxybound.ProxyBoundRegisterServerPacket
import net.voxelpi.voxcloud.cloud.link.protocol.proxybound.ProxyBoundUnregisterServerPacket
import net.voxelpi.voxcloud.controller.ControllerApplication
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactDescriptor
import net.voxelpi.voxcloud.controller.api.instance.ControllerInstanceService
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
import java.util.UUID
import kotlin.collections.component1
import kotlin.collections.component2
import kotlin.io.path.bufferedReader
import kotlin.io.path.createDirectories
import kotlin.io.path.exists
import kotlin.io.path.isDirectory
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.name

class ControllerInstanceServiceImpl(
    private val application: ControllerApplication,
    private val coroutineScope: CoroutineScope,
    private val link: ControllerCloudLink,
    private val templateService: ControllerInstanceTemplateService,
    private val persistentInstancesDirectory: Path,
    private val tempInstancesDirectory: Path,
) : ControllerInstanceService {

    private var proxy: ControllerProxyImpl? = null

    private val servers: MutableMap<UUID, ControllerServerImpl> = mutableMapOf()

    private val serverPortAllocator = ServerPortAllocator(application.config.serverPorts)

    fun init(safeMode: Boolean) {
        val gson = GsonBuilder().apply {
            setPrettyPrinting()
            setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
        }.create()

        link.registerHandler { packet: ControllerBoundInstanceLifecycleUpdatePacket, _: CloudId ->
            updateInstanceLifecycle(packet.instanceId, packet.lifecycleState)
        }

        // Skip proxy creation if controller is in safe mode.
        if (!safeMode) {
            runBlocking {
                // Create a proxy.
                val proxy = createProxy().getOrElse {
                    logger.error(it) { "Failed to start proxy. ${it.localizedMessage}" }
                    return@runBlocking
                }
                logger.info { "Created proxy '${proxy.id}' (${proxy.id.uniqueId})" }

                // Prepare the proxy.
                proxy.prepare().getOrElse {
                    logger.error(it) { "Failed to prepare proxy ${proxy.id}" }
                    return@runBlocking
                }

                // Start the proxy.
                proxy.start()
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
                val serverResult = runBlocking { createServer(serverConfig) }
                if (serverResult.isFailure) {
                    logger.error(serverResult.exceptionOrNull()) { "Failed to create server '${serverConfig.id}'" }
                    continue
                }
                val server = serverResult.getOrThrow()
                logger.info { "Loaded server '${server.id}' (${server.id.uniqueId})" }

                // Prepare the server
                server.prepare().getOrElse {
                    logger.error(it) { "Failed to prepare server ${server.id}" }
                    continue
                }

                // Start the server if "start on load" is enabled.
                if (serverConfig.startOnLoad && !safeMode) {
                    logger.info { "Starting server '${server.id}'" }
                    server.start()
                }
            } catch (exception: Exception) {
                logger.error(exception) { "Failed to create server '${serverConfig.id}'" }
            }
        }
    }

    internal fun updateInstanceLifecycle(instanceId: CloudId, lifecycleState: InstanceLifecycleState) {
        val proxy = this.proxy
        if (proxy != null && instanceId.qualifier == proxy.id.qualifier) {
            proxy.lifecycleState = lifecycleState
            proxy.lastHeartbeatTime = System.currentTimeMillis()
            coroutineScope.launch(Dispatchers.IO) {
                proxy.properties[InstanceProperties.LIFECYCLE_STATE] = lifecycleState
                if (lifecycleState == InstanceLifecycleState.STARTED) {
                    proxy.tags.add(InstanceTags.ONLINE)
                } else {
                    proxy.tags.remove(InstanceTags.ONLINE)
                }
            }

            // Register existing servers if proxy was just started.
            if (lifecycleState == InstanceLifecycleState.STARTED) {
                val onlineServers = servers.values.filter { it.lifecycleState == InstanceLifecycleState.STARTED }.map { it.id to it.port }
                link.sendPacketToProxy(ProxyBoundRegisterMultipleServersPacket(onlineServers))
            }

            logger.info { "Proxy is now ${lifecycleState.id}" }
            return
        }

        val server = server(instanceId)
        if (server != null) {
            server.lifecycleState = lifecycleState
            server.lastHeartbeatTime = System.currentTimeMillis()
            coroutineScope.launch(Dispatchers.IO) {
                server.properties[InstanceProperties.LIFECYCLE_STATE] = lifecycleState
                if (lifecycleState == InstanceLifecycleState.STARTED) {
                    server.tags.add(InstanceTags.ONLINE)
                } else {
                    server.tags.remove(InstanceTags.ONLINE)
                }
            }
            logger.info { "Server '${instanceId.name}' is now ${lifecycleState.id}" }

            // Register server on proxy.
            if (proxy?.process?.alive == true) {
                when (lifecycleState) {
                    InstanceLifecycleState.STARTING -> {}
                    InstanceLifecycleState.STARTED -> ControllerApplication.link.sendPacketToProxy(ProxyBoundRegisterServerPacket(server.id, server.port))
                    InstanceLifecycleState.STOPPING -> ControllerApplication.link.sendPacketToProxy(ProxyBoundUnregisterServerPacket(server.id))
                    InstanceLifecycleState.STOPPED -> {}
                }
            }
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
        return servers.size + 1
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

    override fun findAllServers(tags: Set<Key>): Collection<ControllerServer> {
        return servers.values.filter {
            it.tags.containsAll(tags)
        }
    }

    override fun findAnyServer(tags: Set<Key>): ControllerServer? {
        return findAllServers(tags).randomOrNull()
    }

    override fun serverIds(): Set<CloudId> {
        return servers.values.map(ControllerServerImpl::id).toSet()
    }

    override fun serverCount(): Int {
        return servers.size
    }

    suspend fun createProxy(): Result<ControllerProxyImpl> = runCatching {
        // Create configuration.
        val id = CloudId.createProxy()
        val template = templateService.proxyTemplate() ?: throw Exception("Proxy template is not configured")
        val config = ControllerProxyConfig.Template(id, template)

        // Create instance directory.
        val directory = tempInstancesDirectory.resolve(id.name)
        directory.createDirectories()

        // Get the proxy port.
        val port = application.config.port

        // Create proxy instance.
        val proxy = ControllerProxyImpl.create(application.controller, application.cloud.entityService, config, directory, port).getOrThrow()
        this.proxy = proxy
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

    suspend fun createServer(config: ControllerServerConfig): Result<ControllerServerImpl> = runCatching {
        if (server(config.id.name) != null) {
            throw IllegalArgumentException("A server with the id '${config.id}' is already registered.'")
        }

        // Create instance directory.
        val directory = (if (config.persistent) persistentInstancesDirectory else tempInstancesDirectory).resolve(config.id.name)
        directory.createDirectories()

        // Get an unused port.
        val port = serverPortAllocator.allocatePort() ?: run {
            throw Exception("Unable to allocate a free server port")
        }

        // Create server instance.
        val server = ControllerServerImpl.create(application.controller, application.cloud.entityService, config, directory, port)
        this.servers[server.id.uniqueId] = server
        server
    }

    @ApiStatus.Internal
    fun handleProxyDelete() {
        this.proxy = null
    }

    @ApiStatus.Internal
    fun handleServerDelete(id: CloudId) {
        this.servers.remove(id.uniqueId)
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
            )
        }
    }

    companion object {
        private val logger = KotlinLogging.logger {}
    }
}
