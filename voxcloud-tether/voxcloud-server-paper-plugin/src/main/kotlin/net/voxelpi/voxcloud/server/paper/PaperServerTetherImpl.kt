package net.voxelpi.voxcloud.server.paper

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import net.voxelpi.mclib.api.storage.ConfigurateWrapper
import net.voxelpi.mclib.api.storage.ConfigurationWrapper
import net.voxelpi.mclib.server.paper.api.dispatcher.PaperAsyncCoroutineDispatcher
import net.voxelpi.mclib.server.paper.api.serialization.configurate.PaperMCLibConfigurateSerializers
import net.voxelpi.voxcloud.cloud.CloudContextImpl
import net.voxelpi.voxcloud.cloud.cache.RedisCloudCache
import net.voxelpi.voxcloud.cloud.link.RabbitMQClient
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.CloudBoundShutdownPacket
import net.voxelpi.voxcloud.cloud.vault.HikariCloudVault
import net.voxelpi.voxcloud.server.ServerTetherImpl
import net.voxelpi.voxcloud.server.link.RabbitMQServerCloudLink
import net.voxelpi.voxcloud.server.message.ServerTetherMessageService
import net.voxelpi.voxcloud.server.paper.api.PaperCloudBridge
import net.voxelpi.voxcloud.server.paper.api.PaperServerTether
import net.voxelpi.voxcloud.server.paper.link.PaperServerHeartbeat
import net.voxelpi.voxcloud.tether.TetherOperationMode
import org.bukkit.plugin.ServicePriority
import org.slf4j.Logger
import org.spongepowered.configurate.gson.GsonConfigurationLoader

class PaperServerTetherImpl(
    val plugin: PaperServerTetherPlugin,
    mode: TetherOperationMode,
) : ServerTetherImpl(mode), PaperServerTether {

    override val coroutineScope: CoroutineScope = CoroutineScope(SupervisorJob() + PaperAsyncCoroutineDispatcher(plugin))

    private val configWrapper: ConfigurationWrapper<PaperServerTetherConfig> = ConfigurationWrapper.create(
        plugin.dataPath.resolve("config.json"),
        GsonConfigurationLoader.builder(),
        listOf(PaperMCLibConfigurateSerializers.serializers),
    )

    override val config: PaperServerTetherConfig
        get() = configWrapper.config

    override val lang: ConfigurateWrapper = ConfigurateWrapper.fromResource(
        plugin.dataPath.resolve("lang.json"),
        plugin.getResource("lang.json")!!,
        GsonConfigurationLoader.builder()
    )

    override val messageService: ServerTetherMessageService = createMessageService()

    val rabbitMQClient: RabbitMQClient = RabbitMQClient("server-$id", config.rabbitMQClient)

    override val link: RabbitMQServerCloudLink = RabbitMQServerCloudLink(id, rabbitMQClient, logger)

    override val cache: RedisCloudCache = RedisCloudCache(config.cache)

    override val vault: HikariCloudVault = HikariCloudVault(id)

    override val heartbeat: PaperServerHeartbeat = PaperServerHeartbeat(rabbitMQClient, config.heartbeat, id, logger, plugin)

    override val cloud: CloudContextImpl

    override val server: PaperServerContextImpl

    val logger: Logger
        get() = plugin.slF4JLogger

    override val port: Int
        get() = plugin.server.port

    init {
        // Register cloud provider.
        PaperCloudBridge.register(this)
        plugin.server.servicesManager.register(PaperServerTether::class.java, this, plugin, ServicePriority.Normal)

        // Start RabbitMQ client.
        rabbitMQClient.connect().onFailure {
            logger.error("Failed to connect to cloud messaging broker")
            throw it
        }
        logger.info("Connected to cloud messaging broker")

        // Connect to the cloud cache.
        cache.connect().onFailure {
            logger.error("Failed to connect to cache database")
            throw it
        }
        logger.info("Connected to cloud cache database")

        // Connect to the cloud vault.
        vault.connect(config.vault).onFailure {
            logger.error("Failed to connect to vault database. ${it.message}")
            throw it
        }
        logger.info("Connected to cloud vault database")

        // Start cloud link.
        link.start().onFailure {
            logger.error("Failed to start server cloud link")
            throw it
        }
        logger.info("Started cloud link")

        // Start heartbeat.
        heartbeat.start()
        logger.info("Started heartbeat")

        // Register shutdown hook.
        link.registerCloudHandler { packet: CloudBoundShutdownPacket, _ ->
            logger.info("Received shutdown packet by cloud (${packet.reason}), stopping instance")
            plugin.server.shutdown()
        }

        // Create the cloud context.
        cloud = CloudContextImpl(cache, link, vault, coroutineScope)
        runBlocking { cloud.init() }
        logger.info("Created the cloud context")

        // Create the server context.
        server = runBlocking { PaperServerContextImpl.create(this@PaperServerTetherImpl, cloud, link, plugin.server, mode) }.getOrThrow()
        logger.info("Created the paper server context")

        // Send lifecycle state update to cloud.
        runBlocking { server.markAsOnline() }
        logger.info("VoxCloud tether has been successfully started")
    }

    internal suspend fun destroy() {
        // Send lifecycle state update to cloud.
        server.markAsOffline()

        // Stop services.
        server.cleanup()
        cloud.cleanup()

        // Cleanup resources.
        heartbeat.stop()
        coroutineScope.cancel("Server shutdown")
        link.stop()
        rabbitMQClient.disconnect()
        cache.shutdown()
        vault.disconnect()

        // Unregister cloud provider.
        PaperCloudBridge.unregister()
        plugin.server.servicesManager.unregister(this)
    }
}
