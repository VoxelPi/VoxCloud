package net.voxelpi.voxcloud.server.instance.server.monitor

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.server.api.instance.server.WatchedServer
import net.voxelpi.voxcloud.server.api.instance.server.WatchedServerMonitor
import java.util.UUID

class WatchedServerMonitorImpl(
    private val monitorService: WatchedServerMonitorService,
    override val watchedTags: Set<Key>,
) : WatchedServerMonitor {

    val uniqueId: UUID = UUID.randomUUID()

    override var onServerAdd: (WatchedServer) -> Unit = {}
    override var onServerUpdate: (WatchedServer) -> Unit = {}
    override var onServerRemove: (WatchedServer) -> Unit = {}

    internal val watchedServers: MutableSet<CloudId> = mutableSetOf()

    internal fun shouldBeWatched(tags: Set<Key>): Boolean {
        return tags.containsAll(watchedTags)
    }

    override fun isWatched(id: CloudId): Boolean {
        return id in watchedServers
    }

    override fun server(id: CloudId): WatchedServer? {
        if (!isWatched(id)) {
            return null
        }
        return monitorService.watchedServer(id)
    }

    override fun server(uniqueId: UUID): WatchedServer? {
        val server = monitorService.watchedServer(uniqueId) ?: return null
        if (!isWatched(server.id)) {
            return null
        }
        return server
    }

    override fun server(name: String): WatchedServer? {
        val server = monitorService.watchedServers().find { it.name == name } ?: return null
        if (!isWatched(server.id)) {
            return null
        }
        return server
    }

    override fun servers(): Collection<WatchedServer> {
        return monitorService.watchedServers().filter { isWatched(it.id) }
    }

    override fun serverCount(): Int {
        return monitorService.watchedServers().count { isWatched(it.id) }
    }

    override fun close() {
        monitorService.destroyServerMonitor(uniqueId)
    }
}
