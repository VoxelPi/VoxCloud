package net.voxelpi.voxcloud.proxy.instance

import net.kyori.adventure.key.Key
import net.voxelpi.event.on
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntitySubscription
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityTracker
import net.voxelpi.voxcloud.cloud.api.entity.event.CloudEntityMonitorEvents
import net.voxelpi.voxcloud.cloud.api.util.KeyFilter
import net.voxelpi.voxcloud.proxy.AbstractProxyContextImpl
import net.voxelpi.voxcloud.proxy.api.instance.ProxyInstanceService
import net.voxelpi.voxcloud.proxy.instance.server.AbstractProxyServerImpl
import org.slf4j.Logger
import java.util.UUID

abstract class AbstractProxyInstanceServiceImpl<out S : AbstractProxyServerImpl, out P : AbstractProxyContextImpl> protected constructor(
    protected val tracker: CloudEntityTracker,
    protected val proxy: P,
    protected val logger: Logger,
) : ProxyInstanceService<S, P> {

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

    override fun serverIds(): Set<CloudId> {
        return tracker.entityIds
    }

    override fun serverCount(): Int {
        return tracker.entities.size
    }

    override fun filterServers(tagFilter: KeyFilter): Collection<S> {
        return tracker.entities.values.filter { it.tags.state().data in tagFilter }.map(::server)
    }

    override fun selectServer(tagFilter: KeyFilter): S? {
        return tracker.entities.values.filter { it.tags.state().data in tagFilter }.randomOrNull()?.let(::server)
    }

    @Deprecated("Use filterServers() instead for complex filters", replaceWith = ReplaceWith("filterServers()"), level = DeprecationLevel.ERROR)
    override fun findAllServers(tags: Set<Key>): Collection<S> {
        return tracker.entities.values.filter { it.tags.containsAll(tags) }.map(::server)
    }

    @Deprecated("Use selectServer() instead for complex filters", replaceWith = ReplaceWith("selectServer()"), level = DeprecationLevel.ERROR)
    override fun findAnyServer(tags: Set<Key>): S? {
        return tracker.entities.values.filter { it.tags.containsAll(tags) }.randomOrNull()?.let(::server)
    }

    open fun cleanup() {
        tracker.close()
    }
}
