package net.voxelpi.voxcloud.proxy.velocity

import com.velocitypowered.api.proxy.ProxyServer
import com.velocitypowered.api.proxy.server.ServerInfo
import net.voxelpi.mclib.api.serialization.configurate.MCLibConfigurateSerializers
import net.voxelpi.mclib.api.storage.ConfigurationWrapper
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstanceLifecycleState
import net.voxelpi.voxcloud.cloud.api.instance.proxy.CloudProxy
import net.voxelpi.voxcloud.cloud.api.link.protocol.cloudbound.CloudBoundServiceLifecycleUpdatePacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.proxybound.ProxyBoundMessagePacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.proxybound.ProxyBoundRegisterServerPacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.proxybound.ProxyBoundUnregisterServerPacket
import net.voxelpi.voxcloud.cloud.link.RabbitMQClient
import net.voxelpi.voxcloud.proxy.ProxyTetherImpl
import net.voxelpi.voxcloud.proxy.TetherProxyImpl
import net.voxelpi.voxcloud.proxy.link.RabbitMQProxyLink
import net.voxelpi.voxcloud.proxy.velocity.api.VelocityProxyTether
import net.voxelpi.voxcloud.proxy.velocity.api.player.VelocityPlayerService
import net.voxelpi.voxcloud.proxy.velocity.player.VelocityPlayerServiceImpl
import org.slf4j.Logger
import org.spongepowered.configurate.gson.GsonConfigurationLoader
import java.net.InetSocketAddress
import kotlin.jvm.optionals.getOrNull

class VelocityProxyTetherImpl(
    private val plugin: VelocityProxyTetherPlugin,
    private val proxy: ProxyServer,
    private val logger: Logger,
) : ProxyTetherImpl(), VelocityProxyTether {

    private val configWrapper = ConfigurationWrapper.create<VelocityProxyTetherConfiguration>(
        plugin.dataDirectory.resolve("config.json"),
        GsonConfigurationLoader.builder(),
        listOf(MCLibConfigurateSerializers.serializers)
    )

    val config: VelocityProxyTetherConfiguration
        get() = configWrapper.config

    override val instance: CloudProxy

    override val instancePlayerService: VelocityPlayerService

    val rabbitMQClient: RabbitMQClient

    val networkLink: RabbitMQProxyLink

    init {
        // Register platform implementation.
        VelocityProxyTether.register(this)

        instance = TetherProxyImpl()

        // Start RabbitMQ client.
        rabbitMQClient = RabbitMQClient("proxy", config.rabbitMQClient)
        rabbitMQClient.connect().onFailure {
            logger.error("Failed to connect to RabbitMQ server")
        }

        // Start network link.
        networkLink = RabbitMQProxyLink(rabbitMQClient, logger)
        networkLink.registerHandler { packet: ProxyBoundMessagePacket ->
            logger.info("Received message via link: '${packet.message}'")
        }
        networkLink.registerHandler { packet: ProxyBoundRegisterServerPacket ->
            // Check if a server with that name already exists.
            if (proxy.getServer(packet.server.name).isPresent) {
                logger.warn("Trying to register already existing server ${packet.server.name}")
                return@registerHandler
            }

            // Register the server.
            val serverInfo = ServerInfo(
                packet.server.name,
                InetSocketAddress("localhost", packet.port),
            )
            proxy.registerServer(serverInfo)
            logger.info("Registered server ${packet.server.name}: $serverInfo")
        }
        networkLink.registerHandler { packet: ProxyBoundUnregisterServerPacket ->
            // Check that a server with that name exists.
            val server = proxy.getServer(packet.server.name).getOrNull() ?: run {
                logger.warn("Trying to unregister non existent server ${packet.server.name}")
                return@registerHandler
            }

            // Unregister the server.
            proxy.unregisterServer(server.serverInfo)
            logger.info("Unregistered server ${packet.server.name}")
        }
        networkLink.start().onFailure {
            logger.error("Failed to start proxy network link")
        }

        // Load services
        instancePlayerService = VelocityPlayerServiceImpl(proxy)

        // Send lifecycle state update to cloud.
        networkLink.sendPacketToCloud(
            CloudBoundServiceLifecycleUpdatePacket(
                instance.serviceId,
                CloudInstanceLifecycleState.STARTED,
            )
        )
    }

    internal fun destroy() {
        // Send lifecycle state update to cloud.
        networkLink.sendPacketToCloud(
            CloudBoundServiceLifecycleUpdatePacket(
                instance.serviceId,
                CloudInstanceLifecycleState.STOPPING,
            )
        )

        // Stop services.
        networkLink.stop()
        rabbitMQClient.disconnect()

        // Unregister platform implementation.
        VelocityProxyTether.unregister()
    }
}
