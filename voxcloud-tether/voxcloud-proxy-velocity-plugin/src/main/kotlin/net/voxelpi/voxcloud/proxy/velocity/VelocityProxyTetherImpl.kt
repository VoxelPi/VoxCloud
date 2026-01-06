package net.voxelpi.voxcloud.proxy.velocity

import com.velocitypowered.api.proxy.ProxyServer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import net.voxelpi.mclib.api.serialization.configurate.MCLibConfigurateSerializers
import net.voxelpi.mclib.api.storage.ConfigurateWrapper
import net.voxelpi.mclib.api.storage.ConfigurationWrapper
import net.voxelpi.mclib.proxy.velocity.api.dispatcher.VelocityCoroutineDispatcher
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategories
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntitySubscription
import net.voxelpi.voxcloud.cloud.api.instance.InstanceLifecycleState
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.proxy.ProxyProperties
import net.voxelpi.voxcloud.cloud.cache.RedisCloudCache
import net.voxelpi.voxcloud.cloud.entity.CloudEntityServiceImpl
import net.voxelpi.voxcloud.cloud.instance.proxy.InternalProxyProperties
import net.voxelpi.voxcloud.cloud.link.RabbitMQClient
import net.voxelpi.voxcloud.cloud.link.protocol.controllerbound.ControllerBoundInstanceLifecycleUpdatePacket
import net.voxelpi.voxcloud.cloud.link.protocol.proxybound.ProxyBoundReloadPacket
import net.voxelpi.voxcloud.cloud.user.CloudUserServiceImpl
import net.voxelpi.voxcloud.cloud.user.data.CloudUserDataStorage
import net.voxelpi.voxcloud.cloud.user.profile.MinecraftProfileProviderImpl
import net.voxelpi.voxcloud.cloud.user.session.CloudUserSessionServiceImpl
import net.voxelpi.voxcloud.cloud.vault.HikariCloudVault
import net.voxelpi.voxcloud.proxy.ProxyTetherImpl
import net.voxelpi.voxcloud.proxy.TetherProxyImpl
import net.voxelpi.voxcloud.proxy.instance.ProxyInstanceServiceImpl
import net.voxelpi.voxcloud.proxy.link.RabbitMQProxyCloudLink
import net.voxelpi.voxcloud.proxy.message.ProxyTetherMessageService
import net.voxelpi.voxcloud.proxy.player.ProxyPlayerQueueService
import net.voxelpi.voxcloud.proxy.velocity.api.VelocityCloudBridge
import net.voxelpi.voxcloud.proxy.velocity.api.VelocityProxyTether
import net.voxelpi.voxcloud.proxy.velocity.command.VelocityProxyCloudCommandService
import net.voxelpi.voxcloud.proxy.velocity.link.VelocityProxyHeartbeat
import net.voxelpi.voxcloud.proxy.velocity.player.VelocityCloudPlayerServiceImpl
import net.voxelpi.voxcloud.proxy.velocity.server.VelocityServerAdapterServiceImpl
import org.slf4j.Logger
import org.spongepowered.configurate.gson.GsonConfigurationLoader

class VelocityProxyTetherImpl(
    val plugin: VelocityProxyTetherPlugin,
    val proxy: ProxyServer,
    override val logger: Logger,
) : ProxyTetherImpl(), VelocityProxyTether {

    override val coroutineScope: CoroutineScope = CoroutineScope(SupervisorJob() + VelocityCoroutineDispatcher(proxy, plugin))

    private val configWrapper = ConfigurationWrapper.create<VelocityProxyTetherConfig>(
        plugin.dataDirectory.resolve("config.json"),
        GsonConfigurationLoader.builder(),
        listOf(MCLibConfigurateSerializers.serializers)
    )

    override val config: VelocityProxyTetherConfig
        get() = configWrapper.config

    override val lang: ConfigurateWrapper = ConfigurateWrapper.fromResource(
        plugin.dataDirectory.resolve("lang.json"),
        this::class.java.getResourceAsStream("/lang.json")!!,
        GsonConfigurationLoader.builder()
    )

    override val messageService: ProxyTetherMessageService = createMessageService()

    override val instance: TetherProxyImpl

    val rabbitMQClient: RabbitMQClient = RabbitMQClient("proxy", config.rabbitMQClient)

    override val cloudLink: RabbitMQProxyCloudLink = RabbitMQProxyCloudLink(id, rabbitMQClient, logger)

    override val cloudCache: RedisCloudCache = RedisCloudCache(config.cache)

    override val cloudVault: HikariCloudVault = HikariCloudVault()

    override val entityService: CloudEntityServiceImpl = CloudEntityServiceImpl(cloudCache, cloudLink, coroutineScope)

    override val entity: CloudEntitySubscription

    override val heartbeat: VelocityProxyHeartbeat = VelocityProxyHeartbeat(rabbitMQClient, config.heartbeat, id, logger, proxy, plugin)

    override val serverAdapterService: VelocityServerAdapterServiceImpl

    override val instanceService: ProxyInstanceServiceImpl

    override val minecraftProfileProvider: MinecraftProfileProviderImpl = MinecraftProfileProviderImpl(cloudVault)

    override val cloudUserDataStorage: CloudUserDataStorage = CloudUserDataStorage(cloudVault, minecraftProfileProvider)

    override val cloudUserSessionService: CloudUserSessionServiceImpl = CloudUserSessionServiceImpl(cloudVault)

    override val cloudPlayerService: VelocityCloudPlayerServiceImpl = VelocityCloudPlayerServiceImpl(this, proxy, plugin, cloudCache, cloudLink, cloudUserDataStorage)

    override val cloudUserService: CloudUserServiceImpl = CloudUserServiceImpl(cloudPlayerService, cloudUserDataStorage)

    override val joinQueueService: ProxyPlayerQueueService

    private val pingService: PingService

    override val commandService: VelocityProxyCloudCommandService

    init {
        // Register cloud provider.
        VelocityCloudBridge.register(this)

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
            logger.error("Failed to start proxy cloud link")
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

        // Load the cloud entity of this proxy.
        entity = runBlocking {
            entityService.subscribeToEntity(CloudEntityCategories.PROXY).getOrThrow()
                ?: throw IllegalStateException("Unable to load tether proxy cloud data of proxy '$id'")
        }

        // Create tether proxy instance.
        instance = TetherProxyImpl(id, entity, InstancePlatform.Proxy.Velocity)
        runBlocking {
            instance.properties.modify {
                this[ProxyProperties.MAX_PLAYER_COUNT] = this[InternalProxyProperties.PING_RESPONSE]!!.maxPlayers
            }
        }
        logger.info("Initiated tether proxy instance")

        // Load instances.
        instanceService = runBlocking { ProxyInstanceServiceImpl.create(entityService, instance, logger).getOrThrow() }

        // Load services
        serverAdapterService = VelocityServerAdapterServiceImpl(this, proxy, instanceService, cloudLink, logger)
        runBlocking { cloudUserService.init() }
        cloudPlayerService.init()
        cloudPlayerService.resourcePackSource = instance.properties[InternalProxyProperties.RESOURCE_PACK]!!
        cloudPlayerService.tabList = instance.properties[InternalProxyProperties.TAB_LIST]!!

        pingService = PingService(proxy, plugin, instance.properties[InternalProxyProperties.PING_RESPONSE]!!)
        joinQueueService = runBlocking { ProxyPlayerQueueService.create(this@VelocityProxyTetherImpl, instance.properties[InternalProxyProperties.JOIN_QUEUES]!!) }.getOrThrow()
        commandService = VelocityProxyCloudCommandService(this, plugin.pluginContainer, proxy)

        // Handle reload.
        cloudLink.registerHandler { _: ProxyBoundReloadPacket, _ ->
            coroutineScope.launch { reload() }
            logger.info("Reloaded configurations")
        }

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
        instanceService.cleanup()
        instance.cleanup()
        heartbeat.stop()
        cloudLink.stop()
        rabbitMQClient.disconnect()
        cloudCache.shutdown()
        cloudVault.disconnect()
        coroutineScope.cancel("Proxy shutdown")

        // Unregister cloud provider.
        VelocityCloudBridge.unregister()
    }

    suspend fun reload() {
        joinQueueService.loadConfig(instance.properties[InternalProxyProperties.JOIN_QUEUES]!!)
        cloudPlayerService.tabList = instance.properties[InternalProxyProperties.TAB_LIST]!!
        pingService.config = instance.properties[InternalProxyProperties.PING_RESPONSE]!!
        cloudPlayerService.resourcePackSource = instance.properties[InternalProxyProperties.RESOURCE_PACK]!!
        coroutineScope.launch {
            instance.properties.modify {
                this[ProxyProperties.MAX_PLAYER_COUNT] = this[InternalProxyProperties.PING_RESPONSE]!!.maxPlayers
            }
        }
    }
}
