package net.voxelpi.voxcloud.proxy.instance

import io.lettuce.core.api.coroutines
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.link.registerCloudHandler
import net.voxelpi.voxcloud.cloud.api.storage.property.MonitoredPropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.tag.MonitoredTagSet
import net.voxelpi.voxcloud.cloud.cache.RedisCloudCache
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.CloudBoundRegisterServerPacket
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.CloudBoundUnregisterServerPacket
import net.voxelpi.voxcloud.proxy.TetherProxyImpl
import net.voxelpi.voxcloud.proxy.api.instance.ProxyInstanceService
import net.voxelpi.voxcloud.proxy.api.link.ProxyCloudLink
import net.voxelpi.voxcloud.proxy.instance.server.ProxyServerImpl
import org.slf4j.Logger
import java.util.UUID

class ProxyInstanceServiceImpl(
    private val cache: RedisCloudCache,
    private val link: ProxyCloudLink,
    private val proxy: TetherProxyImpl,
    private val coroutineScope: CoroutineScope,
    private val logger: Logger,
) : ProxyInstanceService {

    private val servers: MutableMap<UUID, ProxyServerImpl> = mutableMapOf()

    init {
        link.registerCloudHandler { packet: CloudBoundRegisterServerPacket, sender ->
            coroutineScope.launch(Dispatchers.IO) { registerServer(packet.serverId) }
        }
        link.registerCloudHandler { packet: CloudBoundUnregisterServerPacket, sender ->
            coroutineScope.launch(Dispatchers.IO) { unregisterServer(packet.serverId) }
        }
    }

    suspend fun init() {
        cache.connection.coroutines().smembers("servers").collect { qualifier ->
            registerServer(CloudId.fromQualifier(qualifier))
        }
    }

    private suspend fun registerServer(id: CloudId) {
        val uniqueId = id.uniqueId
        if (servers.containsKey(uniqueId)) {
            return
        }

        val serverProperties = MonitoredPropertyMap.load(cache, "server:$uniqueId:properties")
        val serverTags = MonitoredTagSet.load(cache, "server", id)
        val server = ProxyServerImpl(id, serverProperties, serverTags)
        this.servers[server.id.uniqueId] = server
        logger.info("Registered server '${id.name}' (${id.uniqueId})")
    }

    private fun unregisterServer(id: CloudId) {
        val server = this.servers.remove(id.uniqueId) ?: return
        logger.info("Unregistered server '${id.name}' (${id.uniqueId})")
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

    override fun proxy(): TetherProxyImpl? {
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
}
