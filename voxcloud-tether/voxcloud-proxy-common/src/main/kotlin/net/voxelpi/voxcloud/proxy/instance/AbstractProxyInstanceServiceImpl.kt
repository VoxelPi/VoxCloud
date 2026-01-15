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

abstract class AbstractProxyInstanceServiceImpl<out I : ProxyInstanceImpl, out S : AbstractProxyServerImpl, out P : AbstractProxyContextImpl> protected constructor(
    protected val tracker: CloudEntityTracker,
    protected val proxy: P,
) : ProxyInstanceService<I, S, P> {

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

    abstract override fun instance(id: CloudId): I?

    abstract override fun instance(uniqueId: UUID): I?

    abstract override fun instance(name: String): I?

    override fun instance(base: String, index: Int): I? {
        val name = CloudId.create(base, index).name
        return instance(name)
    }

    override fun proxy(): P {
        return proxy
    }

    protected abstract fun server(entity: CloudEntitySubscription): S

    override fun server(id: CloudId): S? {
        return tracker.entities[id]?.let(::server)
    }

    override fun server(uniqueId: UUID): S? {
        return tracker.entityId(uniqueId)?.let(::server)
    }

    override fun server(name: String): S? {
        return tracker.entityId(name)?.let(::server)
    }

    override fun server(base: String, index: Int): S? {
        return tracker.entityId(CloudId.create(base, index).name)?.let(::server)
    }

    override fun servers(): Map<CloudId, S> {
        return tracker.entities.mapValues { (id, entity) -> server(entity) }
    }

    override fun findAllServers(tags: Set<Key>): Collection<S> {
        return tracker.entities.values.filter { it.tags.containsAll(tags) }.map { server(it) }
    }

    override fun findAnyServer(tags: Set<Key>): S? {
        return findAllServers(tags).randomOrNull()
    }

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
