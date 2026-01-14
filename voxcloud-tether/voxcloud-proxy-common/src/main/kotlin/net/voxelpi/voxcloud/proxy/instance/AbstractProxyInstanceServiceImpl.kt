package net.voxelpi.voxcloud.proxy.instance

import net.kyori.adventure.key.Key
import net.voxelpi.event.on
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntitySubscription
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityTracker
import net.voxelpi.voxcloud.cloud.api.entity.event.CloudEntityMonitorEvents
import net.voxelpi.voxcloud.proxy.AbstractProxyContextImpl
import net.voxelpi.voxcloud.proxy.api.instance.ProxyInstanceService
import net.voxelpi.voxcloud.proxy.instance.server.AbstractProxyServerImpl
import java.util.UUID

abstract class AbstractProxyInstanceServiceImpl protected constructor(
    protected val tracker: CloudEntityTracker,
) : ProxyInstanceService {

    init {
        // Configure server tracker.
        tracker.on { event: CloudEntityMonitorEvents.StartTrackingEntity ->
            registerServer(event.entity)
        }
        tracker.on { event: CloudEntityMonitorEvents.StopTrackingEntity ->
            unregisterServer(event.entity)
        }
        tracker.entities.values.forEach(::registerServer)
    }

    protected abstract fun registerServer(entity: CloudEntitySubscription)

    protected abstract fun unregisterServer(entity: CloudEntitySubscription)

    abstract override fun instance(id: CloudId): ProxyInstanceImpl?

    abstract override fun instance(uniqueId: UUID): ProxyInstanceImpl?

    abstract override fun instance(name: String): ProxyInstanceImpl?

    abstract override fun instance(base: String, index: Int): ProxyInstanceImpl?

    abstract override fun proxy(): AbstractProxyContextImpl

    protected abstract fun server(entity: CloudEntitySubscription): AbstractProxyServerImpl

    abstract override fun server(id: CloudId): AbstractProxyServerImpl?

    abstract override fun server(uniqueId: UUID): AbstractProxyServerImpl?

    abstract override fun server(name: String): AbstractProxyServerImpl?

    abstract override fun server(base: String, index: Int): AbstractProxyServerImpl?

    abstract override fun servers(): Map<CloudId, AbstractProxyServerImpl>

    abstract override fun findAllServers(tags: Set<Key>): Collection<AbstractProxyServerImpl>

    abstract override fun findAnyServer(tags: Set<Key>): AbstractProxyServerImpl?

    override fun serverIds(): Set<CloudId> {
        return tracker.entityIds
    }

    override fun serverCount(): Int {
        return tracker.entities.size
    }

    open fun cleanup() {
        tracker.close()
    }
}
