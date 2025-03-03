package net.voxelpi.voxcloud.server.instance

import io.lettuce.core.api.coroutines
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.server.ServerTags
import net.voxelpi.voxcloud.cloud.api.link.registerCloudHandler
import net.voxelpi.voxcloud.cloud.api.storage.property.MonitoredPropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.tag.MonitoredTag
import net.voxelpi.voxcloud.cloud.api.storage.tag.MonitoredTagSet
import net.voxelpi.voxcloud.cloud.cache.RedisCloudCache
import net.voxelpi.voxcloud.cloud.instance.AsyncCloudInstanceServiceImpl
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.CloudBoundRegisterProxyPacket
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.CloudBoundRegisterServerPacket
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.CloudBoundUnregisterProxyPacket
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.CloudBoundUnregisterServerPacket
import net.voxelpi.voxcloud.server.TetherServerImpl
import net.voxelpi.voxcloud.server.api.instance.ServerInstanceService
import net.voxelpi.voxcloud.server.api.link.ServerCloudLink
import net.voxelpi.voxcloud.server.instance.proxy.ServerProxyImpl
import net.voxelpi.voxcloud.server.instance.server.ServerServerImpl
import net.voxelpi.voxcloud.server.instance.server.WatchedServerImpl
import net.voxelpi.voxcloud.server.instance.server.WatchedServerMonitorImpl
import org.slf4j.Logger
import java.util.UUID

class ServerInstanceServiceImpl(
    private val cloudCache: RedisCloudCache,
    private val cloudLink: ServerCloudLink,
    private val tetherServer: TetherServerImpl,
    private val coroutineScope: CoroutineScope,
    private val logger: Logger,
) : AsyncCloudInstanceServiceImpl, ServerInstanceService {

    private val serverIds: MutableSet<CloudId> = mutableSetOf(tetherServer.id)
    private var proxyId: CloudId? = null

    private val monitoredServers: MutableMap<UUID, WatchedServerImpl> = mutableMapOf()
    private val monitoredTags: MutableMap<Key, MonitoredTag> = mutableMapOf()
    private val monitors: MutableMap<UUID, WatchedServerMonitorImpl> = mutableMapOf()

    init {
        cloudLink.registerCloudHandler { packet: CloudBoundRegisterServerPacket, sender ->
            coroutineScope.launch(Dispatchers.IO) { registerServer(packet.serverId) }
        }
        cloudLink.registerCloudHandler { packet: CloudBoundUnregisterServerPacket, sender ->
            coroutineScope.launch(Dispatchers.IO) { unregisterServer(packet.serverId) }
        }
        cloudLink.registerCloudHandler { packet: CloudBoundRegisterProxyPacket, sender ->
            coroutineScope.launch(Dispatchers.IO) { registerProxy(packet.proxyId) }
        }
        cloudLink.registerCloudHandler { packet: CloudBoundUnregisterProxyPacket, sender ->
            coroutineScope.launch(Dispatchers.IO) { unregisterProxy(packet.proxyId) }
        }
    }

    suspend fun init() {
        cloudCache.connection.coroutines().get("proxy")?.let { qualifier ->
            registerProxy(CloudId.fromQualifier(qualifier))
        }
        cloudCache.connection.coroutines().smembers("servers").collect { qualifier ->
            registerServer(CloudId.fromQualifier(qualifier))
        }
    }

    private suspend fun registerServer(id: CloudId) {
        serverIds.add(id)
        logger.info("Registered server '${id.name}' (${id.uniqueId})")
    }

    private suspend fun unregisterServer(id: CloudId) {
        serverIds.remove(id)

        // Handle monitors.
        if (id.uniqueId in monitoredServers) {
            val server = monitoredServers.remove(id.uniqueId)!!
            for (monitor in monitors.values) {
                if (monitor.isWatched(id)) {
                    monitor.watchedServers.remove(id)
                    runCatching { monitor.onServerRemove(server) }.onFailure {
                        logger.error("Failure in onServerRemove for server '${server.name}'", it)
                    }
                }
            }
        }
        logger.info("Unregistered server '${id.name}' (${id.uniqueId})")
    }

    private suspend fun registerProxy(id: CloudId) {
        this.proxyId = id
        logger.info("Registered proxy '${id.name}' (${id.uniqueId})")
    }

    private suspend fun unregisterProxy(id: CloudId) {
        this.proxyId = null
        logger.info("Unregistered proxy '${id.name}' (${id.uniqueId})")
    }

    override suspend fun instance(id: CloudId): ServerInstanceImpl? {
        // Check if the id is of the tether server.
        if (id == tetherServer.id) {
            return ServerServerImpl.Tether(tetherServer)
        }

        // Check if the id is of the proxy.
        if (id == proxyId) {
            return ServerProxyImpl(id, cloudCache)
        }

        // Check if the id is of any watched server.
        if (id.uniqueId in monitoredServers) {
            return ServerServerImpl.Watched(monitoredServers[id.uniqueId]!!)
        }

        // Check if the id is of any remote server.
        if (id in serverIds) {
            return ServerServerImpl.Remote(id, cloudCache)
        }

        // No instance found.
        return null
    }

    override suspend fun instance(uniqueId: UUID): ServerInstanceImpl? {
        // Check if the id is of the tether server.
        if (uniqueId == tetherServer.id.uniqueId) {
            return ServerServerImpl.Tether(tetherServer)
        }

        // Check if the id is of the proxy.
        if (uniqueId == proxyId?.uniqueId && proxyId != null) {
            return ServerProxyImpl(proxyId!!, cloudCache)
        }

        // Check if the id is of any watched server.
        if (uniqueId in monitoredServers) {
            return ServerServerImpl.Watched(monitoredServers[uniqueId]!!)
        }

        // Check if the id is of any remote server.
        if (uniqueId in serverIds.map(CloudId::uniqueId)) {
            val id = serverIds.find { it.uniqueId == uniqueId }!!
            return ServerServerImpl.Remote(id, cloudCache)
        }

        // No instance found.
        return null
    }

    override suspend fun instance(name: String): ServerInstanceImpl? {
        // Check if the id is of the tether server.
        if (name == tetherServer.id.name) {
            return ServerServerImpl.Tether(tetherServer)
        }

        // Check if the id is of the proxy.
        if (name == proxyId?.name && proxyId != null) {
            return ServerProxyImpl(proxyId!!, cloudCache)
        }

        // Check if the id is of any watched server.
        if (monitoredServers.values.any { it.name == name }) {
            return ServerServerImpl.Watched(monitoredServers.values.find { it.name == name }!!)
        }

        // Check if the id is of any remote server.
        if (name in serverIds.map(CloudId::name)) {
            val id = serverIds.find { it.name == name }!!
            return ServerServerImpl.Remote(id, cloudCache)
        }

        // No instance found.
        return null
    }

    override suspend fun instance(base: String, index: Int): ServerInstanceImpl? {
        return instance("$base-$index")
    }

    override fun instances(): Flow<ServerInstanceImpl> {
        return flow {
            proxyId?.let { emit(ServerProxyImpl(proxyId!!, cloudCache)) }
            for (serverId in serverIds) {
                if (serverId == tetherServer.id) {
                    emit(ServerServerImpl.Tether(tetherServer))
                } else if (serverId.uniqueId in monitoredServers) {
                    emit(ServerServerImpl.Watched(monitoredServers[serverId.uniqueId]!!))
                } else {
                    emit(ServerServerImpl.Remote(serverId, cloudCache))
                }
            }
        }
    }

    override fun instanceIds(): Collection<CloudId> {
        val instanceIds = mutableSetOf<CloudId>()
        instanceIds.addAll(serverIds)
        proxyId?.let(instanceIds::add)
        return instanceIds
    }

    override fun instanceCount(): Int {
        return serverIds.size + 1
    }

    override suspend fun proxy(): ServerProxyImpl? {
        return proxyId?.let { ServerProxyImpl(proxyId!!, cloudCache) }
    }

    override suspend fun server(id: CloudId): ServerServerImpl? {
        // Check if the id is of the tether server.
        if (id == tetherServer.id) {
            return ServerServerImpl.Tether(tetherServer)
        }

        // Check if the id is of any watched server.
        if (id.uniqueId in monitoredServers) {
            return ServerServerImpl.Watched(monitoredServers[id.uniqueId]!!)
        }

        // Check if the id is of any remote server.
        if (id in serverIds) {
            return ServerServerImpl.Remote(id, cloudCache)
        }

        // No instance found.
        return null
    }

    override suspend fun server(uniqueId: UUID): ServerServerImpl? {
        // Check if the id is of the tether server.
        if (uniqueId == tetherServer.id.uniqueId) {
            return ServerServerImpl.Tether(tetherServer)
        }

        // Check if the id is of any watched server.
        if (uniqueId in monitoredServers) {
            return ServerServerImpl.Watched(monitoredServers[uniqueId]!!)
        }

        // Check if the id is of any remote server.
        if (uniqueId in serverIds.map(CloudId::uniqueId)) {
            val id = serverIds.find { it.uniqueId == uniqueId }!!
            return ServerServerImpl.Remote(id, cloudCache)
        }

        // No instance found.
        return null
    }

    override suspend fun server(name: String): ServerServerImpl? {
        // Check if the id is of the tether server.
        if (name == tetherServer.id.name) {
            return ServerServerImpl.Tether(tetherServer)
        }

        // Check if the id is of any watched server.
        if (monitoredServers.values.any { it.name == name }) {
            return ServerServerImpl.Watched(monitoredServers.values.find { it.name == name }!!)
        }

        // Check if the id is of any remote server.
        if (name in serverIds.map(CloudId::name)) {
            val id = serverIds.find { it.name == name }!!
            return ServerServerImpl.Remote(id, cloudCache)
        }

        // No instance found.
        return null
    }

    override suspend fun server(base: String, index: Int): ServerServerImpl? {
        return server("$base-$index")
    }

    override fun servers(): Flow<ServerServerImpl> {
        return flow {
            for (serverId in serverIds) {
                if (serverId == tetherServer.id) {
                    emit(ServerServerImpl.Tether(tetherServer))
                } else if (serverId.uniqueId in monitoredServers) {
                    emit(ServerServerImpl.Watched(monitoredServers[serverId.uniqueId]!!))
                } else {
                    emit(ServerServerImpl.Remote(serverId, cloudCache))
                }
            }
        }
    }

    override fun serverIds(): Collection<CloudId> {
        return serverIds
    }

    override fun serverCount(): Int {
        return serverIds.size
    }

    private fun isServerWatched(id: CloudId): Boolean {
        return id.uniqueId in monitoredServers
    }

    override suspend fun createServerMonitor(watchedTags: Collection<Key>, openOnly: Boolean): WatchedServerMonitorImpl {
        val fullWatchedTags = mutableSetOf<Key>()
        if (openOnly) {
            fullWatchedTags.add(ServerTags.OPEN)
        }
        fullWatchedTags.addAll(watchedTags)

        // Register previously unwatched keys.
        val newTags = (fullWatchedTags - monitoredTags.keys).toSet()
        for (tagKey in newTags) {
            val tag = MonitoredTag.load(cloudCache, "server", tagKey, unwatchOnDelete = false)
            tag.onUpdate = { entriesAfter, entriesBefore ->
                handleTagUpdate(tag, entriesAfter, entriesBefore)
            }
            tag.onDelete = { entriesBefore ->
                handleTagUpdate(tag, emptySet(), entriesBefore)
            }
            monitoredTags[tagKey] = tag
        }

        // Create monitor.
        val monitor = WatchedServerMonitorImpl(this, fullWatchedTags)
        this.monitors[monitor.uniqueId] = monitor

        // Find existing servers.
        val candidateServers = mutableMapOf<CloudId, MutableSet<Key>>()
        for (tagId in watchedTags) {
            val tag = monitoredTags[tagId]!!
            for (server in tag.entries()) {
                if (server in candidateServers) {
                    candidateServers[server]!!.add(tagId)
                } else {
                    candidateServers[server] = mutableSetOf(tagId)
                }
            }
        }
        val initialServers = candidateServers.filter { it.value.containsAll(watchedTags) }.keys
        monitor.watchedServers.addAll(initialServers)

        // Register new servers.
        val newServers = initialServers.filterNot { it.uniqueId in monitoredServers }
        for (serverId in newServers) {
            registerWatchedServer(serverId)
        }

        return monitor
    }

    internal fun destroyServerMonitor(uniqueId: UUID) {
        // Destroy monitor
        val monitor = monitors.remove(uniqueId) ?: return

        // Stop listening to no longer needed tags.
        val tags = monitor.watchedTags
        val stillActiveTags = monitors.values.map(WatchedServerMonitorImpl::watchedTags).flatten().toSet()
        val noLongerNeededTags = tags - stillActiveTags
        for (tagKey in noLongerNeededTags) {
            val tag = monitoredTags.remove(tagKey) ?: continue
            tag.cleanup()
        }
    }

    private suspend fun registerWatchedServer(serverId: CloudId): WatchedServerImpl {
        val properties = MonitoredPropertyMap.load(cloudCache, "server:${serverId.uniqueId}:properties", false)
        val tags = MonitoredTagSet.load(cloudCache, "server", serverId, unwatchOnDelete = false)
        val server = WatchedServerImpl(serverId, properties, tags)
        server.properties.onUpdate = { handleServerUpdate(server) }
        server.tags.onUpdate = { handleServerUpdate(server) }
        monitoredServers[server.id.uniqueId] = server
        return server
    }

    private fun handleTagUpdate(tag: MonitoredTag, entriesAfter: Set<CloudId>, entriesBefore: Set<CloudId>) {
        val addedEntries = entriesAfter - entriesBefore
        val removedEntries = entriesBefore - entriesAfter

        coroutineScope.launch {
            val addedServersTags: MutableMap<CloudId, Set<Key>> = mutableMapOf()
            for (server in addedEntries) {
                val tags = mutableSetOf<Key>(tag.id)
                for (tag in monitoredTags.values) {
                    if (server in tag) {
                        tags.add(tag.id)
                    }
                }
                addedServersTags[server] = tags
            }

            for ((serverId, tags) in addedServersTags) {
                for (monitor in monitors.values) {
                    // Only continue if server is not being watched but should be.
                    if (monitor.isWatched(serverId) || !monitor.shouldBeWatched(tags)) {
                        continue
                    }

                    // Add the server if it was previously unwatched.
                    if (!isServerWatched(serverId)) {
                        registerWatchedServer(serverId)
                    }
                    val server = monitoredServers[serverId.uniqueId]!!

                    // Add server to monitor.
                    monitor.watchedServers.add(server.id)
                    runCatching { monitor.onServerAdd(server) }.onFailure {
                        logger.error("Error in onServerAdd", it)
                    }
                }
            }

            val removedServersTags: MutableMap<CloudId, Pair<WatchedServerImpl, Set<Key>>> = mutableMapOf()
            for (serverId in removedEntries) {
                val server = monitoredServers[serverId.uniqueId] ?: continue

                val tags = mutableSetOf<Key>(tag.id)
                for (tag in monitoredTags.values) {
                    if (serverId in tag) {
                        tags.add(tag.id)
                    }
                }
                removedServersTags[server.id] = Pair(server, tags)
            }

            val serverRemoveCandidates = mutableListOf<WatchedServerImpl>()
            for ((serverId, data) in removedServersTags) {
                val (server, tags) = data
                for (monitor in monitors.values) {
                    // Only continue if server is being watched but should not be.
                    if (!monitor.isWatched(serverId) || monitor.shouldBeWatched(tags)) {
                        continue
                    }

                    monitor.watchedServers.remove(serverId)
                    runCatching { monitor.onServerRemove(server) }.onFailure {
                        logger.error("Error in onServerRemove", it)
                    }
                    serverRemoveCandidates.add(server)
                }
            }

            for (server in serverRemoveCandidates) {
                if (monitors.values.none { it.isWatched(server.id) }) {
                    server.cleanup()
                    monitoredServers.remove(server.id.uniqueId)
                }
            }
        }
    }

    private fun handleServerUpdate(server: WatchedServerImpl) {
        for (monitor in monitors.values) {
            if (monitor.isWatched(server.id)) {
                runCatching { monitor.onServerUpdate(server) }.onFailure {
                    logger.error("Error in onServerUpdate", it)
                }
            }
        }
    }

    fun watchedServer(serverId: CloudId): WatchedServerImpl? {
        return monitoredServers[serverId.uniqueId]
    }

    fun watchedServer(uniqueId: UUID): WatchedServerImpl? {
        return monitoredServers[uniqueId]
    }

    fun watchedServers(): Collection<WatchedServerImpl> {
        return monitoredServers.values
    }
}
