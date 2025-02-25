package net.voxelpi.voxcloud.proxy.cloud.instance

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.storage.property.MonitoredPropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.tag.MonitoredTagSet
import net.voxelpi.voxcloud.cloud.cache.RedisCloudCache
import net.voxelpi.voxcloud.proxy.TetherProxyImpl
import net.voxelpi.voxcloud.proxy.api.cloud.instance.ProxyInstanceService
import net.voxelpi.voxcloud.proxy.cloud.instance.server.ProxyServerImpl
import org.slf4j.LoggerFactory
import java.util.UUID

class ProxyInstanceServiceImpl(
    private val cache: RedisCloudCache,
    private val proxy: TetherProxyImpl,
) : ProxyInstanceService {

    private val servers: MutableMap<UUID, ProxyServerImpl> = mutableMapOf()

    init {
        cache.watchKeyPrefix("server:") { key, action ->
            when (action) {
                "new" -> {
                    logger.info("NEW instance $key")
                }
                "del" -> {
                    logger.info("DEL instance $key")
                }
            }
        }

        for (key in cache.connection.sync().keys("server:*:id")) {
            val uniqueId = UUID.fromString(key.split(':')[1])
            if (servers.containsKey(uniqueId)) {
                continue
            }

            val id = CloudId.fromQualifier(cache.connection.sync().get("server:$uniqueId:id"))
            val serverProperties = MonitoredPropertyMap(cache, "server:$uniqueId:properties")
            val serverTags = MonitoredTagSet(cache, "server:$uniqueId:tags")
            val platform = InstancePlatform.Server.Paper
            val server = ProxyServerImpl(id, platform, serverProperties, serverTags)
            this.servers[server.id.uniqueId] = server
            logger.info("Loaded existing server ${id.qualifier}")
        }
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

    override fun serverCount(): Int {
        return servers.size
    }

    companion object {
        private val logger = LoggerFactory.getLogger(ProxyInstanceServiceImpl::class.java)
    }
}
