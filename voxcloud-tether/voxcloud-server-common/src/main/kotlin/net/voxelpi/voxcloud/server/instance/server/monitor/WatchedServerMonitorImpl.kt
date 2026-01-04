package net.voxelpi.voxcloud.server.instance.server.monitor

import net.voxelpi.event.on
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.event.CloudEntityUpdateEvent
import net.voxelpi.voxcloud.cloud.api.entity.monitor.CloudEntityMonitor
import net.voxelpi.voxcloud.cloud.api.entity.monitor.event.CloudEntityStartTrackingEvent
import net.voxelpi.voxcloud.cloud.api.entity.monitor.event.CloudEntityStopTrackingEvent
import net.voxelpi.voxcloud.cloud.api.util.KeyFilter
import net.voxelpi.voxcloud.server.api.instance.server.WatchedServer
import net.voxelpi.voxcloud.server.api.instance.server.WatchedServerMonitor
import java.util.UUID

class WatchedServerMonitorImpl(
    private val entityMonitor: CloudEntityMonitor,
) : WatchedServerMonitor {

    override var onServerAdd: (WatchedServer) -> Unit = {}
    override var onServerUpdate: (WatchedServer) -> Unit = {}
    override var onServerRemove: (WatchedServer) -> Unit = {}

    init {
        entityMonitor.on { event: CloudEntityStartTrackingEvent ->
            val server = WatchedServerImpl(event.entity)
            onServerAdd(server)
        }
        entityMonitor.on { event: CloudEntityStopTrackingEvent ->
            val server = WatchedServerImpl(event.entity)
            onServerRemove(server)
        }
        entityMonitor.on { event: CloudEntityUpdateEvent ->
            val server = WatchedServerImpl(event.entity)
            onServerUpdate(server)
        }
    }

    override val tagFilter: KeyFilter
        get() = entityMonitor.tagFilter

    override fun isWatched(id: CloudId): Boolean {
        return id in entityMonitor.trackedEntities.keys
    }

    override fun server(id: CloudId): WatchedServer? {
        if (!isWatched(id)) {
            return null
        }
        return entityMonitor.trackedEntities[id]?.let(::WatchedServerImpl)
    }

    override fun server(uniqueId: UUID): WatchedServer? {
        val id = entityMonitor.trackedEntities.keys.find { it.uniqueId == uniqueId } ?: return null
        return server(id)
    }

    override fun server(name: String): WatchedServer? {
        val id = entityMonitor.trackedEntities.keys.find { it.name == name } ?: return null
        return server(id)
    }

    override fun servers(): Collection<WatchedServer> {
        return entityMonitor.trackedEntities.values.map(::WatchedServerImpl)
    }

    override fun serverCount(): Int {
        return entityMonitor.trackedEntities.size
    }

    override fun close() {
        entityMonitor.close()
    }
}
