package net.voxelpi.voxcloud.server.paper

import net.voxelpi.mclib.api.storage.ConfigurationWrapper
import net.voxelpi.mclib.server.paper.api.serialization.configurate.PaperMCLibConfigurateSerializers
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstanceLifecycleState
import net.voxelpi.voxcloud.cloud.api.instance.server.CloudServer
import net.voxelpi.voxcloud.cloud.api.link.protocol.cloudbound.CloudBoundInstanceLifecycleUpdatePacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.serverbound.ServerBoundMessagePacket
import net.voxelpi.voxcloud.cloud.link.RabbitMQClient
import net.voxelpi.voxcloud.cloud.vault.HikariCloudVault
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

    override val cloudLink: RabbitMQServerLink

    override val cloudVault: HikariCloudVault = HikariCloudVault()

    val logger: Logger
        get() = plugin.slF4JLogger

    init {
        // Register platform implementation.
        PaperServerTether.register(this)
        server.servicesManager.register(PaperServerTether::class.java, this, plugin, ServicePriority.Normal)

        // Create tether server instance.
        instance = TetherServerImpl(id)

        // Start RabbitMQ client.
        rabbitMQClient = RabbitMQClient("server-${instance.id}", config.rabbitMQClient)
        rabbitMQClient.connect().onFailure {
            logger.error("Failed to connect to RabbitMQ server")
        }

        // Start network link.
        cloudLink = RabbitMQServerLink(rabbitMQClient, instance.id, logger)
        cloudLink.registerHandler { packet: ServerBoundMessagePacket ->
            logger.info("Received message via link: '${packet.message}'")
        }
        cloudLink.start().onFailure {
            logger.error("Failed to start server network link")
        }

        // Connect to the cloud vault.
        cloudVault.connect(config.vault).onFailure {
            logger.error("Failed to connect to vault database ${it.message}", it)
        }

        // Create instance services.
        instancePlayerService = PaperPlayerServiceImpl(plugin)

        // Send lifecycle state update to cloud.
        cloudLink.sendPacketToCloud(
            CloudBoundInstanceLifecycleUpdatePacket(
                instance.id,
                CloudInstanceLifecycleState.STARTED,
            )
        )
    }

    internal fun destroy() {
        // Send lifecycle state update to cloud.
        cloudLink.sendPacketToCloud(
            CloudBoundInstanceLifecycleUpdatePacket(
                instance.id,
                CloudInstanceLifecycleState.STOPPING,
            )
        )

        // Stop services.
        cloudLink.stop()
        rabbitMQClient.disconnect()
        cloudVault.disconnect()

        // Unregister platform implementation.
        PaperServerTether.unregister()
        server.servicesManager.unregister(this)
    }
}
