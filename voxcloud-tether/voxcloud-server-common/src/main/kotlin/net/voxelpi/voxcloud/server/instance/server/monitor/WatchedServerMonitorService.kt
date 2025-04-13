package net.voxelpi.voxcloud.server.instance.server.monitor

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.instance.server.ServerTags
import net.voxelpi.voxcloud.cloud.api.storage.property.MonitoredPropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.tag.MonitoredTag
import net.voxelpi.voxcloud.cloud.api.storage.tag.MonitoredTagSet
import org.slf4j.Logger
import java.util.UUID

class WatchedServerMonitorService(
    private val cloudCache: CloudCache,
    private val coroutineScope: CoroutineScope,
    private val logger: Logger,
) {

    private val monitoredServers: MutableMap<UUID, WatchedServerImpl> = mutableMapOf()
    private val monitoredTags: MutableMap<Key, MonitoredTag> = mutableMapOf()
    private val monitors: MutableMap<UUID, WatchedServerMonitorImpl> = mutableMapOf()

    private fun isServerWatched(id: CloudId): Boolean {
        return id.uniqueId in monitoredServers
    }

    fun watchedServerUniqueIds(): Collection<UUID> {
        return monitoredServers.keys
    }

    fun watchedServer(serverId: CloudId): WatchedServerImpl? {
        return monitoredServers[serverId.uniqueId]
    }

    fun watchedServer(uniqueId: UUID): WatchedServerImpl? {
        return monitoredServers[uniqueId]
    }

    fun watchedServer(name: String): WatchedServerImpl? {
        return monitoredServers.values.find { it.name == name }
    }

    /**
     * Returns all servers that are currently being watched.
     */
    fun watchedServers(): Collection<WatchedServerImpl> {
        return monitoredServers.values
    }

    /**
     * Returns all monitors that are watching the server with the given [id].
     */
    fun watchingMonitors(id: CloudId): Collection<WatchedServerMonitorImpl> {
        return monitors.values.filter { it.isWatched(id) }
    }

    suspend fun createServerMonitor(watchedTags: Collection<Key>, openOnly: Boolean): WatchedServerMonitorImpl {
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

    internal fun unregisterServer(id: CloudId) {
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

    /**
     * Called when the properties / tags of a server are changed.
     */
    private fun handleServerUpdate(server: WatchedServerImpl) {
        for (monitor in watchingMonitors(server.id)) {
            try {
                monitor.onServerUpdate(server)
            } catch (exception: Exception) {
                logger.error("Error in onServerUpdate", exception)
            }
        }
    }
}
