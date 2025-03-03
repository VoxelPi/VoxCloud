package net.voxelpi.voxcloud.proxy.velocity.server

import com.google.common.collect.HashBiMap
import com.velocitypowered.api.proxy.ProxyServer
import com.velocitypowered.api.proxy.server.RegisteredServer
import com.velocitypowered.api.proxy.server.ServerInfo
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.link.protocol.proxybound.ProxyBoundRegisterMultipleServersPacket
import net.voxelpi.voxcloud.cloud.link.protocol.proxybound.ProxyBoundRegisterServerPacket
import net.voxelpi.voxcloud.cloud.link.protocol.proxybound.ProxyBoundUnregisterServerPacket
import net.voxelpi.voxcloud.proxy.api.link.ProxyCloudLink
import net.voxelpi.voxcloud.proxy.api.link.registerHandler
import net.voxelpi.voxcloud.proxy.instance.ProxyInstanceServiceImpl
import net.voxelpi.voxcloud.proxy.velocity.VelocityProxyTetherImpl
import net.voxelpi.voxcloud.proxy.velocity.api.server.VelocityServerAdapterService
import org.slf4j.Logger
import java.net.InetSocketAddress
import java.util.UUID
import kotlin.jvm.optionals.getOrNull

class VelocityServerAdapterServiceImpl(
    private val tether: VelocityProxyTetherImpl,
    private val proxy: ProxyServer,
    private val instanceService: ProxyInstanceServiceImpl,
    link: ProxyCloudLink,
    private val logger: Logger,
) : VelocityServerAdapterService {

    private val serverNameMapping = HashBiMap.create<CloudId, String>()

    private val adapters: MutableMap<UUID, VelocityServerAdapterImpl> = mutableMapOf()

    init {
        link.registerHandler { packet: ProxyBoundRegisterMultipleServersPacket, sender ->
            for ((server, port) in packet.servers) {
                registerServer(server, port)
            }
        }
        link.registerHandler { packet: ProxyBoundRegisterServerPacket, sender ->
            registerServer(packet.server, packet.port)
        }
        link.registerHandler { packet: ProxyBoundUnregisterServerPacket, sender ->
            unregisterServer(packet.server)
        }
    }

    private fun registerServer(serverId: CloudId, port: Int) {
        val name = serverId.name

        // Check if a server with that name already exists.
        if (proxy.getServer(name).isPresent) {
            logger.warn("Trying to register already existing server '$serverId'")
            return
        }

        // Get the cloud server.
        val cloudServer = instanceService.server(serverId) ?: run {
            logger.warn("Trying to register unknown server '$serverId' (${serverId.uniqueId})")
            return
        }

        // Register the server.
        val serverInfo = ServerInfo(
            name,
            InetSocketAddress("localhost", port),
        )
        val velocityServer = proxy.registerServer(serverInfo)
        val adapter = VelocityServerAdapterImpl(tether, cloudServer, velocityServer)
        serverNameMapping[serverId] = velocityServer.serverInfo.name
        adapters[cloudServer.id.uniqueId] = adapter
        logger.info("Registered server '$serverId' (${serverId.uniqueId}): $serverInfo")
    }

    private fun unregisterServer(serverId: CloudId) {
        val name = serverId.name

        // Check that a server with that name exists.
        val server = proxy.getServer(name).getOrNull() ?: run {
            logger.warn("Trying to unregister non existent server '$serverId' (${serverId.uniqueId})")
            return
        }

        // Unregister the server.
        proxy.unregisterServer(server.serverInfo)
        serverNameMapping.remove(serverId)
        adapters.remove(serverId.uniqueId)?.cleanup()
        logger.info("Unregistered server '$serverId' (${serverId.uniqueId})")
    }

    override fun adapter(server: net.voxelpi.voxcloud.proxy.api.instance.server.ProxyServer): VelocityServerAdapterImpl? {
        return adapters[server.id.uniqueId]
    }

    override fun adapter(velocityServer: RegisteredServer): VelocityServerAdapterImpl {
        // Safe, because a registered server must exist in the mapping bimap.
        return adapters[serverNameMapping.inverse()[velocityServer.serverInfo.name]!!.uniqueId]!!
    }

    fun isRegistered(id: CloudId): Boolean {
        return id in serverNameMapping
    }

    fun serverIdFromName(name: String): CloudId? {
        return serverNameMapping.inverse()[name]
    }

    fun serverNameFromId(id: CloudId): String? {
        return serverNameMapping[id]
    }
}
