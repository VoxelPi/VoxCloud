package net.voxelpi.voxcloud.server.paper

import net.voxelpi.mclib.api.storage.ConfigurationWrapper
import net.voxelpi.mclib.server.paper.api.serialization.configurate.PaperMCLibConfigurateSerializers
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstanceLifecycleState
import net.voxelpi.voxcloud.cloud.api.instance.server.CloudServer
import net.voxelpi.voxcloud.cloud.api.link.protocol.cloudbound.CloudBoundServiceLifecycleUpdatePacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.serverbound.ServerBoundMessagePacket
import net.voxelpi.voxcloud.cloud.link.RabbitMQClient
import net.voxelpi.voxcloud.server.ServerTetherImpl
import net.voxelpi.voxcloud.server.TetherServerImpl
import net.voxelpi.voxcloud.server.link.RabbitMQServerLink
import net.voxelpi.voxcloud.server.paper.api.PaperServerTether
import net.voxelpi.voxcloud.server.paper.api.player.PaperPlayerService
import net.voxelpi.voxcloud.server.paper.player.PaperPlayerServiceImpl
import org.bukkit.Server
import org.bukkit.plugin.ServicePriority
import org.slf4j.Logger
import org.spongepowered.configurate.gson.GsonConfigurationLoader

class PaperServerTetherImpl(
    private val plugin: PaperServerTetherPlugin,
    private val server: Server,
) : ServerTetherImpl(), PaperServerTether {

    private val configWrapper: ConfigurationWrapper<PaperServerTetherConfiguration> = ConfigurationWrapper.create(
        plugin.dataPath.resolve("config.json"),
        GsonConfigurationLoader.builder(),
        listOf(PaperMCLibConfigurateSerializers.serializers),
    )

    val config: PaperServerTetherConfiguration
        get() = configWrapper.config

    override val instance: CloudServer

    override val instancePlayerService: PaperPlayerService

    val rabbitMQClient: RabbitMQClient

    val networkLink: RabbitMQServerLink

    val logger: Logger
        get() = plugin.slF4JLogger

    init {
        // Register platform implementation.
        PaperServerTether.register(this)
        server.servicesManager.register(PaperServerTether::class.java, this, plugin, ServicePriority.Normal)

        // Create tether server instance.
        instance = TetherServerImpl()

        // Start RabbitMQ client.
        rabbitMQClient = RabbitMQClient("server-${instance.serviceId}", config.rabbitMQClient)
        rabbitMQClient.connect().onFailure {
            logger.error("Failed to connect to RabbitMQ server")
        }

        // Start network link.
        networkLink = RabbitMQServerLink(rabbitMQClient, instance.serviceId, logger)
        networkLink.registerHandler { packet: ServerBoundMessagePacket ->
            logger.info("Received message via link: '${packet.message}'")
        }
        networkLink.start().onFailure {
            logger.error("Failed to start server network link")
        }

        // Create instance services.
        instancePlayerService = PaperPlayerServiceImpl(plugin)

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
        PaperServerTether.unregister()
        server.servicesManager.unregister(this)
    }
}
