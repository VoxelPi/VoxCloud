package net.voxelpi.voxcloud.server.paper

import net.voxelpi.mclib.api.storage.ConfigurationWrapper
import net.voxelpi.mclib.server.paper.api.serialization.configurate.PaperMCLibConfigurateSerializers
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstanceLifecycleState
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstanceService
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.server.CloudServer
import net.voxelpi.voxcloud.cloud.api.link.protocol.controllerbound.ControllerBoundInstanceLifecycleUpdatePacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.serverbound.ServerBoundMessagePacket
import net.voxelpi.voxcloud.cloud.cache.RedisCloudCache
import net.voxelpi.voxcloud.cloud.link.RabbitMQClient
import net.voxelpi.voxcloud.cloud.user.profile.MinecraftProfileProviderImpl
import net.voxelpi.voxcloud.cloud.vault.HikariCloudVault
import net.voxelpi.voxcloud.server.ServerTetherImpl
import net.voxelpi.voxcloud.server.TetherServerImpl
import net.voxelpi.voxcloud.server.link.RabbitMQServerLink
import net.voxelpi.voxcloud.server.paper.api.PaperServerTether
import net.voxelpi.voxcloud.server.paper.link.PaperServerHeartbeat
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

    val rabbitMQClient: RabbitMQClient

    override val cloudLink: RabbitMQServerLink

    override val cloudCache: RedisCloudCache = RedisCloudCache(config.cache)

    override val cloudVault: HikariCloudVault = HikariCloudVault()

    override val heartbeat: PaperServerHeartbeat

    override val instancePlayerService: PaperPlayerServiceImpl

    override val instanceService: CloudInstanceService
        get() = TODO("Not yet implemented")

    override val minecraftProfileProvider: MinecraftProfileProviderImpl = MinecraftProfileProviderImpl(cloudVault)

    val logger: Logger
        get() = plugin.slF4JLogger

    init {
        // Register platform implementation.
        PaperServerTether.register(this)
        server.servicesManager.register(PaperServerTether::class.java, this, plugin, ServicePriority.Normal)

        // Create tether server instance.
        instance = TetherServerImpl(id, InstancePlatform.Server.Paper)

        // Start RabbitMQ client.
        rabbitMQClient = RabbitMQClient("server-${instance.id}", config.rabbitMQClient)
        rabbitMQClient.connect().onFailure {
            logger.error("Failed to connect to RabbitMQ server")
            throw it
        }
        logger.info("Connected to RabbitMQ server")

        // Start cloud link.
        cloudLink = RabbitMQServerLink(rabbitMQClient, instance.id, logger)
        cloudLink.registerHandler { packet: ServerBoundMessagePacket ->
            logger.info("Received message via link: '${packet.message}'")
        }
        cloudLink.start().onFailure {
            logger.error("Failed to start server cloud link")
            throw it
        }
        logger.info("Started cloud link")

        // Connect to the cloud cache.
        cloudCache.connect().onFailure {
            logger.error("Failed to connect to cache database")
            throw it
        }
        logger.info("Connected to cloud cache database")

        // Connect to the cloud vault.
        cloudVault.connect(config.vault).onFailure {
            logger.error("Failed to connect to vault database. ${it.message}")
            throw it
        }
        logger.info("Connected to cloud vault database")

        // Start heartbeat.
        heartbeat = PaperServerHeartbeat(rabbitMQClient, config.heartbeat, id, logger, server, plugin)
        heartbeat.start()

        // Create instance services.
        instancePlayerService = PaperPlayerServiceImpl(plugin)

        // Send lifecycle state update to cloud.
        cloudLink.sendPacketToController(
            ControllerBoundInstanceLifecycleUpdatePacket(
                instance.id,
                CloudInstanceLifecycleState.STARTED,
            )
        )
    }

    internal fun destroy() {
        // Send lifecycle state update to cloud.
        cloudLink.sendPacketToController(
            ControllerBoundInstanceLifecycleUpdatePacket(
                instance.id,
                CloudInstanceLifecycleState.STOPPING,
            )
        )

        // Stop services.
        heartbeat.stop()
        cloudLink.stop()
        rabbitMQClient.disconnect()
        cloudCache.shutdown()
        cloudVault.disconnect()

        // Unregister platform implementation.
        PaperServerTether.unregister()
        server.servicesManager.unregister(this)
    }
}
