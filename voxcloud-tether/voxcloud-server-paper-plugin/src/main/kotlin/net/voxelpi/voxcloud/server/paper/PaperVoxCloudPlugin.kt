package net.voxelpi.voxcloud.server.paper

import net.voxelpi.mclib.api.storage.ConfigurationWrapper
import net.voxelpi.mclib.server.paper.api.serialization.configurate.PaperMCLibConfigurateSerializers
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstanceLifecycleState
import net.voxelpi.voxcloud.cloud.api.link.protocol.cloudbound.CloudBoundMessagePacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.cloudbound.CloudBoundServiceLifecycleUpdatePacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.serverbound.ServerBoundMessagePacket
import net.voxelpi.voxcloud.cloud.link.RabbitMQClient
import net.voxelpi.voxcloud.server.TetherServerImpl
import net.voxelpi.voxcloud.server.link.RabbitMQServerLink
import net.voxelpi.voxcloud.server.paper.api.PaperServerTether
import net.voxelpi.voxcloud.server.paper.player.PaperPlayerServiceImpl
import org.bukkit.plugin.java.JavaPlugin
import org.spongepowered.configurate.gson.GsonConfigurationLoader

class PaperVoxCloudPlugin : JavaPlugin(), PaperServerTether {

    private val configWrapper: ConfigurationWrapper<PaperVoxCloudConfiguration> = ConfigurationWrapper.create(
        dataPath.resolve("config.json"),
        GsonConfigurationLoader.builder(),
        listOf(PaperMCLibConfigurateSerializers.serializers),
    )

    val config: PaperVoxCloudConfiguration
        get() = configWrapper.config

    override lateinit var instance: TetherServerImpl
        private set

    override lateinit var instancePlayerService: PaperPlayerServiceImpl
        private set

    lateinit var rabbitMQClient: RabbitMQClient

    lateinit var networkLink: RabbitMQServerLink

    override fun onEnable() {
        // Register platform implementation.
        PaperServerTether.register(this)

        instance = TetherServerImpl()

        // Start RabbitMQ client.
        rabbitMQClient = RabbitMQClient("server-${instance.serviceId}", config.rabbitMQClient)
        rabbitMQClient.connect().onFailure {
            slF4JLogger.error("Failed to connect to RabbitMQ server")
        }

        // Start network link.
        networkLink = RabbitMQServerLink(rabbitMQClient, instance.serviceId, slF4JLogger)
        networkLink.registerHandler { packet: ServerBoundMessagePacket ->
            logger.info("Received message via link: '${packet.message}'")
        }

        networkLink.sendPacketToCloud(
            CloudBoundServiceLifecycleUpdatePacket(
                instance.serviceId,
                CloudInstanceLifecycleState.STARTED,
            )
        )
        networkLink.start().onFailure {
            slF4JLogger.error("Failed to start server network link")
        }

        // Create services.
        instancePlayerService = PaperPlayerServiceImpl(this)

        // Send lifecycle message to the cloud.
        networkLink.sendPacketToCloud(
            CloudBoundServiceLifecycleUpdatePacket(
                instance.serviceId,
                CloudInstanceLifecycleState.STARTED,
            )
        )
    }

    override fun onDisable() {
        // Send lifecycle message to the cloud.
        networkLink.sendPacketToCloud(
            CloudBoundServiceLifecycleUpdatePacket(
                instance.serviceId,
                CloudInstanceLifecycleState.STOPPING,
            )
        )

        // Stop services
        networkLink.stop()
        rabbitMQClient.disconnect()

        // Unregister platform implementation.
        PaperServerTether.unregister()

        networkLink.sendPacketToCloud(
            CloudBoundMessagePacket("TEST1")
        )
    }
}
