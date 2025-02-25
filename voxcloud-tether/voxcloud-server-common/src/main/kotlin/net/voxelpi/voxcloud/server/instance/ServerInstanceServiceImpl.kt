package net.voxelpi.voxcloud.server.instance

import io.lettuce.core.api.coroutines
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.cache.RedisCloudCache
import net.voxelpi.voxcloud.cloud.instance.AsyncCloudInstanceServiceImpl
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.CloudBoundRegisterProxyPacket
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.CloudBoundRegisterServerPacket
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.CloudBoundUnregisterProxyPacket
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.CloudBoundUnregisterServerPacket
import net.voxelpi.voxcloud.server.TetherServerImpl
import net.voxelpi.voxcloud.server.api.instance.ServerInstanceService
import net.voxelpi.voxcloud.server.instance.proxy.ServerProxyImpl
import net.voxelpi.voxcloud.server.instance.server.ServerServerImpl
import net.voxelpi.voxcloud.server.link.RabbitMQServerLink
import org.slf4j.Logger
import java.util.UUID

class ServerInstanceServiceImpl(
    private val cloudCache: RedisCloudCache,
    private val cloudLink: RabbitMQServerLink,
    private val tetherServer: TetherServerImpl,
    private val coroutineScope: CoroutineScope,
    private val logger: Logger,
) : AsyncCloudInstanceServiceImpl, ServerInstanceService {

    private val serverIds: MutableSet<CloudId> = mutableSetOf(tetherServer.id)
    private var proxyId: CloudId? = null

    init {
        cloudLink.registerCloudHandler { packet: CloudBoundRegisterServerPacket, sender ->
            coroutineScope.launch(Dispatchers.IO) { registerServer(packet.serverId) }
        }
        cloudLink.registerCloudHandler { packet: CloudBoundUnregisterServerPacket, sender ->
            coroutineScope.launch(Dispatchers.IO) { unregisterServer(packet.serverId) }
        }
        cloudLink.registerCloudHandler { packet: CloudBoundRegisterProxyPacket, sender ->
            coroutineScope.launch(Dispatchers.IO) { registerProxy(packet.proxyId) }
        }
        cloudLink.registerCloudHandler { packet: CloudBoundUnregisterProxyPacket, sender ->
            coroutineScope.launch(Dispatchers.IO) { unregisterProxy(packet.proxyId) }
        }
    }

    suspend fun init() {
        cloudCache.connection.coroutines().get("proxy")?.let { qualifier ->
            registerProxy(CloudId.fromQualifier(qualifier))
        }
        cloudCache.connection.coroutines().smembers("servers").collect { qualifier ->
            registerServer(CloudId.fromQualifier(qualifier))
        }
    }

    private suspend fun registerServer(id: CloudId) {
        serverIds.add(id)
        logger.info("Registered server '${id.name}' (${id.uniqueId})")
    }

    private suspend fun unregisterServer(id: CloudId) {
        serverIds.remove(id)
        logger.info("Unregistered server '${id.name}' (${id.uniqueId})")
    }

    private suspend fun registerProxy(id: CloudId) {
        this.proxyId = id
        logger.info("Registered proxy '${id.name}' (${id.uniqueId})")
    }

    private suspend fun unregisterProxy(id: CloudId) {
        this.proxyId = null
        logger.info("Unregistered proxy '${id.name}' (${id.uniqueId})")
    }

    override suspend fun instance(id: CloudId): ServerInstanceImpl? {
        // Check if the id is of the tether server.
        if (id == tetherServer.id) {
            return ServerServerImpl.Tether(tetherServer)
        }

        // Check if the id is of the proxy.
        if (id == proxyId) {
            return ServerProxyImpl(id, cloudCache)
        }

        // Check if the id is of any remote server.
        if (id in serverIds) {
            return ServerServerImpl.Remote(id, cloudCache)
        }

        // No instance found.
        return null
    }

    override suspend fun instance(uniqueId: UUID): ServerInstanceImpl? {
        // Check if the id is of the tether server.
        if (uniqueId == tetherServer.id.uniqueId) {
            return ServerServerImpl.Tether(tetherServer)
        }

        // Check if the id is of the proxy.
        if (uniqueId == proxyId?.uniqueId && proxyId != null) {
            return ServerProxyImpl(proxyId!!, cloudCache)
        }

        // Check if the id is of any remote server.
        if (uniqueId in serverIds.map(CloudId::uniqueId)) {
            val id = serverIds.find { it.uniqueId == uniqueId }!!
            return ServerServerImpl.Remote(id, cloudCache)
        }

        // No instance found.
        return null
    }

    override suspend fun instance(name: String): ServerInstanceImpl? {
        // Check if the id is of the tether server.
        if (name == tetherServer.id.name) {
            return ServerServerImpl.Tether(tetherServer)
        }

        // Check if the id is of the proxy.
        if (name == proxyId?.name && proxyId != null) {
            return ServerProxyImpl(proxyId!!, cloudCache)
        }

        // Check if the id is of any remote server.
        if (name in serverIds.map(CloudId::name)) {
            val id = serverIds.find { it.name == name }!!
            return ServerServerImpl.Remote(id, cloudCache)
        }

        // No instance found.
        return null
    }

    override suspend fun instance(base: String, index: Int): ServerInstanceImpl? {
        return instance("$base-$index")
    }

    override fun instances(): Flow<ServerInstanceImpl> {
        return flow {
            proxyId?.let { emit(ServerProxyImpl(proxyId!!, cloudCache)) }
            for (serverId in serverIds) {
                if (serverId == tetherServer.id) {
                    emit(ServerServerImpl.Tether(tetherServer))
                } else {
                    emit(ServerServerImpl.Remote(serverId, cloudCache))
                }
            }
        }
    }

    override fun instanceIds(): Collection<CloudId> {
        val instanceIds = mutableSetOf<CloudId>()
        instanceIds.addAll(serverIds)
        proxyId?.let(instanceIds::add)
        return instanceIds
    }

    override fun instanceCount(): Int {
        return serverIds.size + 1
    }

    override suspend fun proxy(): ServerProxyImpl? {
        return proxyId?.let { ServerProxyImpl(proxyId!!, cloudCache) }
    }

    override suspend fun server(id: CloudId): ServerServerImpl? {
        // Check if the id is of the tether server.
        if (id == tetherServer.id) {
            return ServerServerImpl.Tether(tetherServer)
        }

        // Check if the id is of any remote server.
        if (id in serverIds) {
            return ServerServerImpl.Remote(id, cloudCache)
        }

        // No instance found.
        return null
    }

    override suspend fun server(uniqueId: UUID): ServerServerImpl? {
        // Check if the id is of the tether server.
        if (uniqueId == tetherServer.id.uniqueId) {
            return ServerServerImpl.Tether(tetherServer)
        }

        // Check if the id is of any remote server.
        if (uniqueId in serverIds.map(CloudId::uniqueId)) {
            val id = serverIds.find { it.uniqueId == uniqueId }!!
            return ServerServerImpl.Remote(id, cloudCache)
        }

        // No instance found.
        return null
    }

    override suspend fun server(name: String): ServerServerImpl? {
        // Check if the id is of the tether server.
        if (name == tetherServer.id.name) {
            return ServerServerImpl.Tether(tetherServer)
        }

        // Check if the id is of any remote server.
        if (name in serverIds.map(CloudId::name)) {
            val id = serverIds.find { it.name == name }!!
            return ServerServerImpl.Remote(id, cloudCache)
        }

        // No instance found.
        return null
    }

    override suspend fun server(base: String, index: Int): ServerServerImpl? {
        return server("$base-$index")
    }

    override fun servers(): Flow<ServerServerImpl> {
        return flow {
            for (serverId in serverIds) {
                if (serverId == tetherServer.id) {
                    emit(ServerServerImpl.Tether(tetherServer))
                } else {
                    emit(ServerServerImpl.Remote(serverId, cloudCache))
                }
            }
        }
    }

    override fun serverIds(): Collection<CloudId> {
        return serverIds
    }

    override fun serverCount(): Int {
        return serverIds.size
    }
}
