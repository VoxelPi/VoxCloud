package net.voxelpi.voxcloud.proxy.velocity.server

import com.google.common.collect.HashBiMap
import com.velocitypowered.api.proxy.ProxyServer
import com.velocitypowered.api.proxy.server.RegisteredServer
import com.velocitypowered.api.proxy.server.ServerInfo
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.link.protocol.proxybound.ProxyBoundRegisterServerPacket
import net.voxelpi.voxcloud.cloud.link.protocol.proxybound.ProxyBoundUnregisterServerPacket
import net.voxelpi.voxcloud.proxy.link.RabbitMQProxyLink
import net.voxelpi.voxcloud.proxy.velocity.api.server.VelocityProxyServerRegistry
import org.slf4j.Logger
import java.net.InetSocketAddress
import kotlin.jvm.optionals.getOrNull

class VelocityProxyServerRegistryImpl(
    private val proxy: ProxyServer,
    link: RabbitMQProxyLink,
    private val logger: Logger,
) : VelocityProxyServerRegistry {

    init {
        link.registerHandler(this::handleRegisterServerPacket)
        link.registerHandler(this::handleUnregisterServerPacket)
    }

    private val serverNameMapping = HashBiMap.create<CloudId, String>()

    private fun handleRegisterServerPacket(packet: ProxyBoundRegisterServerPacket, sender: CloudId) {
        val name = packet.server.name

        // Check if a server with that name already exists.
        if (proxy.getServer(name).isPresent) {
            logger.warn("Trying to register already existing server ${packet.server.name}")
            return
        }

        // Register the server.
        val serverInfo = ServerInfo(
            name,
            InetSocketAddress("localhost", packet.port),
        )
        val server = proxy.registerServer(serverInfo)
        serverNameMapping[packet.server] = server.serverInfo.name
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
        logger.info("Unregistered server ${packet.server.name}")
    }

    override fun cloudIdOfServer(server: RegisteredServer): CloudId {
        // Safe, because a registered server must exist in the mapping bimap.
        return serverNameMapping.inverse()[server.serverInfo.name]!!
    }

    override fun isRegistered(id: CloudId): Boolean {
        return id in serverNameMapping
    }

    override fun serverIdFromName(name: String): CloudId? {
        return serverNameMapping.inverse()[name]
    }

    override fun serverNameFromId(id: CloudId): String? {
        return serverNameMapping[id]
    }
}
