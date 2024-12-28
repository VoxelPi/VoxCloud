package net.voxelpi.voxcloud.platform.server.paper

import net.voxelpi.mclib.api.storage.ConfigurationWrapper
import net.voxelpi.mclib.server.paper.api.serialization.configurate.PaperMCLibConfigurateSerializers
import net.voxelpi.voxcloud.network.api.NetworkId
import net.voxelpi.voxcloud.network.api.link.protocol.cloudbound.CloudBoundMessagePacket
import net.voxelpi.voxcloud.network.api.link.protocol.cloudbound.CloudBoundServiceLifecycleUpdatePacket
import net.voxelpi.voxcloud.network.api.link.protocol.serverbound.ServerBoundMessagePacket
import net.voxelpi.voxcloud.network.api.service.ServiceLifecycle
import net.voxelpi.voxcloud.network.api.service.server.NetworkServer
import net.voxelpi.voxcloud.network.link.RabbitMQClient
import net.voxelpi.voxcloud.platform.server.link.RabbitMQServerLink
import net.voxelpi.voxcloud.platform.server.paper.api.VoxCloudPaperPlatform
import net.voxelpi.voxcloud.platform.server.paper.player.PaperPlayerServiceImpl
import org.bukkit.plugin.java.JavaPlugin
import org.spongepowered.configurate.gson.GsonConfigurationLoader

class PaperVoxCloudPlugin : JavaPlugin(), VoxCloudPaperPlatform {

    private val configWrapper: ConfigurationWrapper<PaperVoxCloudConfiguration> = ConfigurationWrapper.create(
        dataPath.resolve("config.json"),
        GsonConfigurationLoader.builder(),
        listOf(PaperMCLibConfigurateSerializers.serializers),
    )

    val config: PaperVoxCloudConfiguration
        get() = configWrapper.config

    lateinit var serviceId: NetworkId

    override val service: NetworkServer
        get() = TODO("Not yet implemented")

    override lateinit var platformPlayerService: PaperPlayerServiceImpl
        private set

    lateinit var rabbitMQClient: RabbitMQClient

    lateinit var networkLink: RabbitMQServerLink

    override fun onEnable() {
        // Register platform implementation.
        VoxCloudPaperPlatform.register(this)

        serviceId = NetworkId.fromQualifier(System.getenv("voxcloud_service_qualifier"))

        // Start RabbitMQ client.
        rabbitMQClient = RabbitMQClient("server-$serviceId", config.rabbitMQClient)
        rabbitMQClient.connect().onFailure {
            slF4JLogger.error("Failed to connect to RabbitMQ server")
        }

        // Start network link.
        networkLink = RabbitMQServerLink(rabbitMQClient, serviceId, slF4JLogger)
        networkLink.registerHandler { packet: ServerBoundMessagePacket ->
            logger.info("Received message via link: '${packet.message}'")
        }

        networkLink.sendPacketToCloud(
            CloudBoundServiceLifecycleUpdatePacket(
                serviceId,
                ServiceLifecycle.STARTED,
            )
        )
        networkLink.start().onFailure {
            slF4JLogger.error("Failed to start server network link")
        }

        // Create services.
        platformPlayerService = PaperPlayerServiceImpl(this)

        // Send lifecycle message to the cloud.
        networkLink.sendPacketToCloud(
            CloudBoundServiceLifecycleUpdatePacket(
                serviceId,
                ServiceLifecycle.STARTED,
            )
        )
    }

    override fun onDisable() {
        // Send lifecycle message to the cloud.
        networkLink.sendPacketToCloud(
            CloudBoundServiceLifecycleUpdatePacket(
                serviceId,
                ServiceLifecycle.STOPPING,
            )
        )

        // Stop services
        networkLink.stop()
        rabbitMQClient.disconnect()

        // Unregister platform implementation.
        VoxCloudPaperPlatform.unregister()

        networkLink.sendPacketToCloud(
            CloudBoundMessagePacket("TEST1")
        )
    }
}
