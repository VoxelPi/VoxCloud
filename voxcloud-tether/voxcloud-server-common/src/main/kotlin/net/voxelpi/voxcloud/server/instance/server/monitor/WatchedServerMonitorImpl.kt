package net.voxelpi.voxcloud.server.instance.server.monitor

import net.voxelpi.event.on
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityTracker
import net.voxelpi.voxcloud.cloud.api.entity.event.CloudEntityMonitorEvents
import net.voxelpi.voxcloud.cloud.api.entity.event.CloudEntityUpdateEvent
import net.voxelpi.voxcloud.cloud.api.util.KeyFilter
import net.voxelpi.voxcloud.server.api.instance.server.WatchedServer
import net.voxelpi.voxcloud.server.api.instance.server.WatchedServerMonitor
import java.util.UUID

class WatchedServerMonitorImpl(
    private val tracker: CloudEntityTracker,
) : WatchedServerMonitor {

    override var onServerAdd: (WatchedServer) -> Unit = {}
    override var onServerUpdate: (WatchedServer) -> Unit = {}
    override var onServerRemove: (WatchedServer) -> Unit = {}

    init {
        tracker.on { event: CloudEntityMonitorEvents.StartTrackingEntity ->
            val server = WatchedServerImpl(event.entity)
            onServerAdd(server)
        }
        tracker.on { event: CloudEntityMonitorEvents.StopTrackingEntity ->
            val server = WatchedServerImpl(event.entity)
            onServerRemove(server)
        }
        tracker.on { event: CloudEntityUpdateEvent ->
            val server = WatchedServerImpl(event.entity)
            onServerUpdate(server)
        }
    }

    override val tagFilter: KeyFilter
        get() = tracker.tagFilter

    override fun isWatched(id: CloudId): Boolean {
        return id in tracker.entities.keys
    }

    override fun server(id: CloudId): WatchedServer? {
        if (!isWatched(id)) {
            return null
        }
        return tracker.entities[id]?.let(::WatchedServerImpl)
    }

    override fun server(uniqueId: UUID): WatchedServer? {
        val id = tracker.entities.keys.find { it.uniqueId == uniqueId } ?: return null
        return server(id)
    }

    override fun server(name: String): WatchedServer? {
        val id = tracker.entities.keys.find { it.name == name } ?: return null
        return server(id)
    }

    override fun servers(): Collection<WatchedServer> {
        return tracker.entities.values.map(::WatchedServerImpl)
    }

    override fun serverCount(): Int {
        return tracker.entities.size
    }

    override fun close() {
        tracker.close()
    }
}
