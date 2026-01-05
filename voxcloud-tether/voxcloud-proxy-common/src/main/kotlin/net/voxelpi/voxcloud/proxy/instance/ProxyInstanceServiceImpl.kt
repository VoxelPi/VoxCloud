package net.voxelpi.voxcloud.proxy.instance

import net.kyori.adventure.key.Key
import net.voxelpi.event.on
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategories
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityService
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntitySubscription
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityTracker
import net.voxelpi.voxcloud.cloud.api.entity.event.CloudEntityMonitorEvents
import net.voxelpi.voxcloud.cloud.api.util.KeyFilter
import net.voxelpi.voxcloud.proxy.TetherProxyImpl
import net.voxelpi.voxcloud.proxy.api.instance.ProxyInstanceService
import net.voxelpi.voxcloud.proxy.instance.server.ProxyServerImpl
import org.slf4j.Logger
import java.util.UUID

class ProxyInstanceServiceImpl private constructor(
    private val tacker: CloudEntityTracker,
    private val proxy: TetherProxyImpl,
    private val logger: Logger,
) : ProxyInstanceService {

    private val servers: MutableMap<UUID, ProxyServerImpl> = mutableMapOf()

    init {
        tacker.on { event: CloudEntityMonitorEvents.StartTrackingEntity ->
            registerServer(event.entity)
        }
        tacker.on { event: CloudEntityMonitorEvents.StopTrackingEntity ->
            unregisterServer(event.entity.id)
        }
        tacker.entities.values.forEach(this::registerServer)
    }

    private fun registerServer(entity: CloudEntitySubscription) {
        val uniqueId = entity.id.uniqueId
        if (servers.containsKey(uniqueId)) {
            logger.error("Duplicate server key $uniqueId")
            throw IllegalStateException("Duplicate server key $uniqueId")
        }

        val server = ProxyServerImpl(entity)
        this.servers[server.id.uniqueId] = server
        logger.info("Registered server '${server.name}' (${server.uniqueId})")
    }

    private fun unregisterServer(id: CloudId) {
        val server = this.servers.remove(id.uniqueId) ?: return
        logger.info("Unregistered server '${server.id.name}' (${server.id.uniqueId})")
    }

    override fun instance(id: CloudId): ProxyInstanceImpl? {
        if (id.qualifier == proxy.id.qualifier) {
            return proxy
        }
        return server(id)
    }

    override fun instance(uniqueId: UUID): ProxyInstanceImpl? {
        if (uniqueId == proxy.id.uniqueId) {
            return proxy
        }
        return server(uniqueId)
    }

    override fun instance(name: String): ProxyInstanceImpl? {
        if (name == proxy.id.name) {
            return proxy
        }
        return server(name)
    }

    override fun instance(base: String, index: Int): ProxyInstanceImpl? {
        if ("$base-$index" == proxy.id.name) {
            return proxy
        }
        return server(base, index)
    }

    override fun instances(): Collection<ProxyInstanceImpl> {
        val instances = mutableListOf<ProxyInstanceImpl>()
        instances.addAll(servers.values)
        instances.add(proxy)
        return instances
    }

    override fun instanceIds(): Collection<CloudId> {
        val instances = mutableListOf<CloudId>()
        instances.addAll(servers.values.map(ProxyServerImpl::id))
        instances.add(proxy.id)
        return instances
    }

    override fun instanceCount(): Int {
        return serverCount() + 1
    }

    override fun proxy(): TetherProxyImpl {
        return proxy
    }

    override fun server(id: CloudId): ProxyServerImpl? {
        return servers[id.uniqueId]
    }

    override fun server(uniqueId: UUID): ProxyServerImpl? {
        return servers[uniqueId]
    }

    override fun server(name: String): ProxyServerImpl? {
        return servers.values.find { it.id.name == name }
    }

    override fun server(base: String, index: Int): ProxyServerImpl? {
        return server("$base-$index")
    }

    override fun servers(): Collection<ProxyServerImpl> {
        return servers.values
    }

    override fun findAllServers(tags: Set<Key>): Collection<ProxyServerImpl> {
        return servers.values.filter {
            it.tags.containsAll(tags)
        }
    }

    override fun findAnyServer(tags: Set<Key>): ProxyServerImpl? {
        return findAllServers(tags).randomOrNull()
    }

    override fun serverIds(): Collection<CloudId> {
        return servers.values.map(ProxyServerImpl::id)
    }

    override fun serverCount(): Int {
        return servers.size
    }

    fun cleanup() {
        tacker.close()
    }

    companion object {

        suspend fun create(
            entityService: CloudEntityService,
            proxy: TetherProxyImpl,
            logger: Logger,
        ): Result<ProxyInstanceServiceImpl> = runCatching {
            val tracker = entityService.createEntityTracker(CloudEntityCategories.SERVER, KeyFilter.Always, "proxy-server-tracker").getOrElse {
                throw IllegalStateException("Failed to create server monitor", it)
            }

            ProxyInstanceServiceImpl(tracker, proxy, logger)
        }
    }
}
