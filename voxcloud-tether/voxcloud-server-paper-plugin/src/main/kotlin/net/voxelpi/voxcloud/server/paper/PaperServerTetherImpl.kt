package net.voxelpi.voxcloud.server.paper

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import net.voxelpi.mclib.api.storage.ConfigurateWrapper
import net.voxelpi.mclib.api.storage.ConfigurationWrapper
import net.voxelpi.mclib.server.paper.api.dispatcher.PaperAsyncCoroutineDispatcher
import net.voxelpi.mclib.server.paper.api.serialization.configurate.PaperMCLibConfigurateSerializers
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategories
import net.voxelpi.voxcloud.cloud.api.entity.monitor.CloudEntitySubscription
import net.voxelpi.voxcloud.cloud.api.instance.InstanceLifecycleState
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.server.ServerProperties
import net.voxelpi.voxcloud.cloud.cache.RedisCloudCache
import net.voxelpi.voxcloud.cloud.entity.CloudEntityServiceImpl
import net.voxelpi.voxcloud.cloud.link.RabbitMQClient
import net.voxelpi.voxcloud.cloud.link.protocol.controllerbound.ControllerBoundInstanceLifecycleUpdatePacket
import net.voxelpi.voxcloud.cloud.user.CloudUserServiceImpl
import net.voxelpi.voxcloud.cloud.user.data.CloudUserDataStorage
import net.voxelpi.voxcloud.cloud.user.profile.MinecraftProfileProviderImpl
import net.voxelpi.voxcloud.cloud.user.session.CloudUserSessionServiceImpl
import net.voxelpi.voxcloud.cloud.vault.HikariCloudVault
import net.voxelpi.voxcloud.server.ServerTetherImpl
import net.voxelpi.voxcloud.server.TetherServerImpl
import net.voxelpi.voxcloud.server.adventure.CloudPlayerAudienceHandler
import net.voxelpi.voxcloud.server.instance.ServerInstanceServiceImpl
import net.voxelpi.voxcloud.server.link.RabbitMQServerCloudLink
import net.voxelpi.voxcloud.server.message.ServerTetherMessageService
import net.voxelpi.voxcloud.server.paper.api.PaperCloudBridge
import net.voxelpi.voxcloud.server.paper.api.PaperServerTether
import net.voxelpi.voxcloud.server.paper.link.PaperServerHeartbeat
import net.voxelpi.voxcloud.server.paper.player.PaperServerCloudPlayerServiceImpl
import org.bukkit.Server
import org.bukkit.plugin.ServicePriority
import org.slf4j.Logger
import org.spongepowered.configurate.gson.GsonConfigurationLoader

class PaperServerTetherImpl(
    private val plugin: PaperServerTetherPlugin,
    private val server: Server,
) : ServerTetherImpl(), PaperServerTether {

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

    override val instance: TetherServerImpl

    val rabbitMQClient: RabbitMQClient = RabbitMQClient("server-$id", config.rabbitMQClient)

    override val cloudLink: RabbitMQServerCloudLink = RabbitMQServerCloudLink(id, rabbitMQClient, logger)

    override val cloudCache: RedisCloudCache = RedisCloudCache(config.cache)

    override val cloudVault: HikariCloudVault = HikariCloudVault()

    override val entityService: CloudEntityServiceImpl = CloudEntityServiceImpl(cloudCache, cloudLink, coroutineScope)

    override val entity: CloudEntitySubscription

    override val heartbeat: PaperServerHeartbeat = PaperServerHeartbeat(rabbitMQClient, config.heartbeat, id, logger, server, plugin)

    override val minecraftProfileProvider: MinecraftProfileProviderImpl = MinecraftProfileProviderImpl(cloudVault)

    override val cloudUserDataStorage: CloudUserDataStorage = CloudUserDataStorage(cloudVault, minecraftProfileProvider)

    override val cloudUserSessionService: CloudUserSessionServiceImpl = CloudUserSessionServiceImpl(cloudVault)

    override val cloudPlayerService: PaperServerCloudPlayerServiceImpl = PaperServerCloudPlayerServiceImpl(this, plugin, entityService, cloudCache)

    override val cloudUserService: CloudUserServiceImpl = CloudUserServiceImpl(cloudPlayerService, cloudUserDataStorage)

    override val cloudPlayerAudienceHandler: CloudPlayerAudienceHandler

    override val cloudInstanceService: ServerInstanceServiceImpl

    val logger: Logger
        get() = plugin.slF4JLogger

    init {
        // Register cloud provider.
        PaperCloudBridge.register(this)
        server.servicesManager.register(PaperServerTether::class.java, this, plugin, ServicePriority.Normal)

        // Start RabbitMQ client.
        rabbitMQClient.connect().onFailure {
            logger.error("Failed to connect to cloud messaging broker")
            throw it
        }
        logger.info("Connected to cloud messaging broker")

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

        // Start cloud link.
        cloudLink.start().onFailure {
            logger.error("Failed to start server cloud link")
            throw it
        }
        logger.info("Started cloud link")

        // Start heartbeat.
        heartbeat.start()
        logger.info("Started heartbeat")

        // Initialize the cloud entity service.
        runBlocking {
            entityService.init()
        }

        // Load the cloud entity of this server.
        entity = runBlocking {
            entityService.subscribeToEntity(CloudEntityCategories.SERVER, id).getOrThrow()
                ?: throw IllegalStateException("Unable to load tether server cloud data $id")
        }

        // Create tether server instance.
        instance = TetherServerImpl(id, entity, InstancePlatform.Server.Paper)
        runBlocking {
            instance.properties.modify {
                this[ServerProperties.MAX_PLAYER_COUNT] = plugin.server.maxPlayers
            }
        }
        logger.info("Initiated tether server instance")

        // Create instance services.
        cloudPlayerAudienceHandler = CloudPlayerAudienceHandler(cloudLink, cloudPlayerService)

        // Initialize services.
        runBlocking { cloudUserService.init() }
        cloudPlayerService.init()

        cloudInstanceService = ServerInstanceServiceImpl(entityService, instance)

        // Send lifecycle state update to cloud.
        cloudLink.sendPacketToController(
            ControllerBoundInstanceLifecycleUpdatePacket(
                instance.id,
                InstanceLifecycleState.STARTED,
            )
        )
        logger.info("VoxCloud tether has been successfully started")
    }

    internal fun destroy() {
        // Send lifecycle state update to cloud.
        cloudLink.sendPacketToController(
            ControllerBoundInstanceLifecycleUpdatePacket(
                instance.id,
                InstanceLifecycleState.STOPPING,
            )
        )

        // Stop services.
        cloudUserService.cleanup()
        cloudPlayerService.cleanup()
        instance.cleanup()
        heartbeat.stop()
        cloudLink.stop()
        rabbitMQClient.disconnect()
        cloudCache.shutdown()
        cloudVault.disconnect()
        coroutineScope.cancel("Server shutdown")

        // Unregister cloud provider.
        PaperCloudBridge.unregister()
        server.servicesManager.unregister(this)
    }
}
