package net.voxelpi.voxcloud.proxy.velocity

import com.velocitypowered.api.proxy.ProxyServer
import net.voxelpi.mclib.api.serialization.configurate.MCLibConfigurateSerializers
import net.voxelpi.mclib.api.storage.ConfigurationWrapper
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstanceLifecycleState
import net.voxelpi.voxcloud.cloud.api.instance.proxy.CloudProxy
import net.voxelpi.voxcloud.cloud.api.link.protocol.cloudbound.CloudBoundServiceLifecycleUpdatePacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.proxybound.ProxyBoundMessagePacket
import net.voxelpi.voxcloud.cloud.link.RabbitMQClient
import net.voxelpi.voxcloud.proxy.ProxyTetherImpl
import net.voxelpi.voxcloud.proxy.TetherProxyImpl
import net.voxelpi.voxcloud.proxy.link.RabbitMQProxyLink
import net.voxelpi.voxcloud.proxy.velocity.api.VelocityProxyTether
import net.voxelpi.voxcloud.proxy.velocity.api.player.VelocityPlayerService
import net.voxelpi.voxcloud.proxy.velocity.player.VelocityPlayerServiceImpl
import net.voxelpi.voxcloud.proxy.velocity.server.VelocityProxyServerRegistryImpl
import org.slf4j.Logger
import org.spongepowered.configurate.gson.GsonConfigurationLoader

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

    override val serverRegistry: VelocityProxyServerRegistryImpl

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
        networkLink.start().onFailure {
            logger.error("Failed to start proxy network link")
        }

        // Load services
        instancePlayerService = VelocityPlayerServiceImpl(proxy)
        serverRegistry = VelocityProxyServerRegistryImpl(proxy, networkLink, logger)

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
