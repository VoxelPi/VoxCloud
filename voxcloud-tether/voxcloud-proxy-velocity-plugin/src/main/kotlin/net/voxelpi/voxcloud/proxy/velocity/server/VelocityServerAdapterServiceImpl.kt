package net.voxelpi.voxcloud.proxy.velocity.server

import com.google.common.collect.HashBiMap
import com.velocitypowered.api.proxy.ProxyServer
import com.velocitypowered.api.proxy.server.RegisteredServer
import com.velocitypowered.api.proxy.server.ServerInfo
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.link.protocol.proxybound.ProxyBoundRegisterServerPacket
import net.voxelpi.voxcloud.cloud.link.protocol.proxybound.ProxyBoundUnregisterServerPacket
import net.voxelpi.voxcloud.proxy.cloud.instance.ProxyInstanceServiceImpl
import net.voxelpi.voxcloud.proxy.link.RabbitMQProxyLink
import net.voxelpi.voxcloud.proxy.velocity.VelocityProxyTetherImpl
import net.voxelpi.voxcloud.proxy.velocity.api.player.VelocityTetherPlayer
import net.voxelpi.voxcloud.proxy.velocity.api.server.VelocityServerAdapterService
import net.voxelpi.voxcloud.proxy.velocity.player.VelocityTetherPlayerImpl
import org.slf4j.Logger
import java.net.InetSocketAddress
import java.util.UUID
import kotlin.jvm.optionals.getOrNull

class VelocityServerAdapterServiceImpl(
    private val tether: VelocityProxyTetherImpl,
    private val proxy: ProxyServer,
    private val instanceService: ProxyInstanceServiceImpl<RegisteredServer, VelocityTetherPlayerImpl>,
    link: RabbitMQProxyLink,
    private val logger: Logger,
) : VelocityServerAdapterService {

    init {
        link.registerHandler(this::handleRegisterServerPacket)
        link.registerHandler(this::handleUnregisterServerPacket)
    }

    private val serverNameMapping = HashBiMap.create<CloudId, String>()

    private val adapters: MutableMap<UUID, VelocityServerAdapterImpl> = mutableMapOf()

    private fun handleRegisterServerPacket(packet: ProxyBoundRegisterServerPacket, sender: CloudId) {
        val name = packet.server.name

        // Check if a server with that name already exists.
        if (proxy.getServer(name).isPresent) {
            logger.warn("Trying to register already existing server ${packet.server.name}")
            return
        }

        // Get the cloud server.
        val cloudServer = instanceService.server(packet.server) ?: run {
            logger.warn("Trying to register unknown server ${packet.server.qualifier}")
            return
        }

        // Register the server.
        val serverInfo = ServerInfo(
            name,
            InetSocketAddress("localhost", packet.port),
        )
        val velocityServer = proxy.registerServer(serverInfo)
        val adapter = VelocityServerAdapterImpl(tether, cloudServer, velocityServer)
        serverNameMapping[packet.server] = velocityServer.serverInfo.name
        adapters[cloudServer.id.uniqueId] = adapter
        logger.info("Registered server ${packet.server.name}: $serverInfo")
    }

    private fun handleUnregisterServerPacket(packet: ProxyBoundUnregisterServerPacket, sender: CloudId) {
        val name = packet.server.name

        // Check that a server with that name exists.
        val server = proxy.getServer(name).getOrNull() ?: run {
            logger.warn("Trying to unregister non existent server ${packet.server.name}")
            return
        }

        // Unregister the server.
        proxy.unregisterServer(server.serverInfo)
        serverNameMapping.remove(packet.server)
        adapters.remove(packet.server.uniqueId)
        logger.info("Unregistered server ${packet.server.name}")
    }

    override fun adapter(server: net.voxelpi.voxcloud.proxy.api.cloud.instance.server.ProxyServer<RegisteredServer, VelocityTetherPlayer>): VelocityServerAdapterImpl? {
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
