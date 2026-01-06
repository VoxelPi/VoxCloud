package net.voxelpi.voxcloud.controller

import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import net.voxelpi.mclib.api.serialization.configurate.MCLibConfigurateSerializers
import net.voxelpi.mclib.api.storage.ConfigurateWrapper
import net.voxelpi.mclib.api.storage.ConfigurationWrapper
import net.voxelpi.voxcloud.cloud.CloudNodeImpl
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.controller.ControllerProperties
import net.voxelpi.voxcloud.cloud.api.controller.ControllerTags
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategories
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntitySubscription
import net.voxelpi.voxcloud.cloud.api.entity.property.state.MutablePropertyMapState
import net.voxelpi.voxcloud.cloud.api.entity.tag.state.MutableTagSetState
import net.voxelpi.voxcloud.cloud.api.serialization.configurate.VoxCloudConfigurateSerializers
import net.voxelpi.voxcloud.cloud.cache.RedisCloudCache
import net.voxelpi.voxcloud.cloud.entity.CloudEntityServiceImpl
import net.voxelpi.voxcloud.cloud.instance.proxy.InternalProxyProperties
import net.voxelpi.voxcloud.cloud.link.RabbitMQClient
import net.voxelpi.voxcloud.cloud.link.protocol.proxybound.ProxyBoundReloadPacket
import net.voxelpi.voxcloud.cloud.message.CloudMessageService
import net.voxelpi.voxcloud.cloud.user.CloudUserServiceImpl
import net.voxelpi.voxcloud.cloud.user.data.CloudUserDataStorage
import net.voxelpi.voxcloud.cloud.user.profile.MinecraftProfileProviderImpl
import net.voxelpi.voxcloud.cloud.user.session.CloudUserSessionServiceImpl
import net.voxelpi.voxcloud.cloud.vault.HikariCloudVault
import net.voxelpi.voxcloud.controller.api.Controller
import net.voxelpi.voxcloud.controller.api.ControllerCloudBridge
import net.voxelpi.voxcloud.controller.artifact.ArtifactServiceImpl
import net.voxelpi.voxcloud.controller.command.CloudCommandManager
import net.voxelpi.voxcloud.controller.console.CloudConsole
import net.voxelpi.voxcloud.controller.coroutine.CloudDispatcher
import net.voxelpi.voxcloud.controller.instance.ControllerInstanceServiceImpl
import net.voxelpi.voxcloud.controller.instance.ControllerInstanceTemplateService
import net.voxelpi.voxcloud.controller.instance.server.ControllerServerImpl
import net.voxelpi.voxcloud.controller.link.ControllerHeartbeat
import net.voxelpi.voxcloud.controller.link.RabbitMQControllerCloudLink
import net.voxelpi.voxcloud.controller.player.ControllerCloudPlayerServiceImpl
import org.spongepowered.configurate.gson.GsonConfigurationLoader
import java.nio.channels.FileChannel
import java.nio.file.StandardOpenOption
import kotlin.system.exitProcess

object ControllerImpl : CloudNodeImpl(), Controller {

    override val id: CloudId = CloudId.create(CloudId.CONTROLLER_NAME)

    private val logger = KotlinLogging.logger {}

    val workspace = ControllerWorkspace()

    private val configWrapper = ConfigurationWrapper.create<ControllerConfig>(
        workspace.configDirectory.resolve("config.json"),
        GsonConfigurationLoader.builder(),
        listOf(MCLibConfigurateSerializers.serializers, VoxCloudConfigurateSerializers.serializers),
    )

    override val config: ControllerConfig
        get() = configWrapper.config

    override val lang: ConfigurateWrapper = ConfigurateWrapper.fromResource(
        workspace.configDirectory.resolve("lang.json"),
        this::class.java.getResourceAsStream("/lang.json")!!,
        GsonConfigurationLoader.builder(),
    )

    override val messageService: CloudMessageService = createMessageService()

    private val coroutineDispatcher = CloudDispatcher()
    override val coroutineScope = CoroutineScope(SupervisorJob() + coroutineDispatcher)

    val instanceTemplateService = ControllerInstanceTemplateService(this)

    private val commandManager = CloudCommandManager(this)

    val console = CloudConsole(this, commandManager)

    val rabbitMQClient = RabbitMQClient("cloud", config.rabbitMQClient)

    override val cloudLink: RabbitMQControllerCloudLink = RabbitMQControllerCloudLink(id, rabbitMQClient)

    override val cloudCache: RedisCloudCache = RedisCloudCache(config.cache)

    override val cloudVault: HikariCloudVault = HikariCloudVault(id)

    override val entityService: CloudEntityServiceImpl = CloudEntityServiceImpl(cloudCache, cloudLink, coroutineScope)

    override lateinit var entity: CloudEntitySubscription

    override val artifactService: ArtifactServiceImpl = ArtifactServiceImpl(
        configDirectory = workspace.artifactConfigDirectory,
        dataDirectory = workspace.artifactsDataDirectory,
    )

    override val instanceService: ControllerInstanceServiceImpl = ControllerInstanceServiceImpl(this, instanceTemplateService)

    override val minecraftProfileProvider: MinecraftProfileProviderImpl = MinecraftProfileProviderImpl(cloudVault)

    override val cloudUserSessionService: CloudUserSessionServiceImpl = CloudUserSessionServiceImpl(cloudVault)

    override val cloudUserDataStorage: CloudUserDataStorage = CloudUserDataStorage(cloudVault, minecraftProfileProvider)

    override val cloudPlayerService: ControllerCloudPlayerServiceImpl = ControllerCloudPlayerServiceImpl(entityService)

    override val cloudUserService: CloudUserServiceImpl = CloudUserServiceImpl(cloudPlayerService, cloudUserDataStorage)

    val heartbeat: ControllerHeartbeat = ControllerHeartbeat(rabbitMQClient, config.heartbeat, instanceService)

    fun start(options: ControllerOptions) {
        console.start()
        console.printHeader()
        if (options.safeMode) {
            logger.warn { "Controller is starting in safe mode" }
        }

        // Lock the directory, so that no other controller instance can accidentally be started.
        lock().onFailure {
            logger.error { "Another instance of the cloud controller is already running is this directory" }
            exitProcess(1)
        }

        // Register cloud provider.
        ControllerCloudBridge.register(this)

        // Setup to workspace directory.
        workspace.setup()
        workspace.loadTetherJars().onFailure {
            logger.error(it) { "Unable to load tether jars" }

            workspace.cleanup()
            exitProcess(1)
        }

        // Start RabbitMQ client.
        rabbitMQClient.connect().onFailure {
            logger.error { "Failed to connect to cloud messaging broker" }

            workspace.cleanup()
            exitProcess(1)
        }
        logger.info { "Connected to cloud messaging broker" }

        // Connect to the cloud cache.
        cloudCache.connect().onFailure {
            logger.error { "Failed to connect to cloud cache database" }

            rabbitMQClient.disconnect()
            workspace.cleanup()
            logger.info { "Finished shutdown" }
            exitProcess(1)
        }
        cloudCache.connection.sync().configSet("notify-keyspace-events", "AK")
        cloudCache.connection.sync().flushdb()
        logger.info { "Connected to cloud cache database" }

        // Connect to the cloud vault.
        cloudVault.connect(config.vault).onFailure {
            logger.error { "Failed to connect to cloud vault database. ${it.message}" }

            cloudCache.shutdown()
            rabbitMQClient.disconnect()
            workspace.cleanup()
            logger.info { "Finished shutdown" }
            exitProcess(1)
        }
        logger.info { "Connected to cloud vault database" }

        // Start cloud link.
        cloudLink.start().onFailure {
            logger.error(it) { "Failed to start controller cloud link" }

            cloudVault.disconnect()
            cloudCache.shutdown()
            rabbitMQClient.disconnect()
            workspace.cleanup()
            logger.info { "Finished shutdown" }
            exitProcess(1)
        }
        logger.info { "Started cloud link" }

        // Initialize the cloud entity service.
        runBlocking {
            entityService.init()
        }

        // Setup controller cache data.
        runBlocking {
            val initialProperties = MutablePropertyMapState().apply {
                this[ControllerProperties.ID] = id
            }
            val initialTags = MutableTagSetState().apply {
                add(ControllerTags.CONTROLLER)
            }
            entity = entityService.createEntity(CloudEntityCategories.CONTROLLER, id, initialProperties, initialTags).getOrElse {
                logger.error(it) { "Failed to create controller cloud entity" }
                exitProcess(1)
            }
        }

        // Initialize player service.
        runBlocking { cloudPlayerService.init() }.getOrThrow()

        // Load user sessions.
        runBlocking { cloudUserSessionService.createTables() }

        // Load users.
        runBlocking { cloudUserDataStorage.init() }
        runBlocking { cloudUserService.init() }
        logger.info { "Loaded ${cloudUserService.userIdentities().size} users" }

        // Load artifact service.
        runBlocking { artifactService.load() }

        instanceTemplateService.load()
        instanceService.init(options.safeMode)

        // Start heartbeat
        heartbeat.start()

        while (true) {
            coroutineDispatcher.executor.runTasks()
            Thread.sleep(10)
        }
    }

    fun stop() {
        cloudUserService.cleanup()
        instanceService.proxy()?.stop()
        instanceService.servers().forEach(ControllerServerImpl::stop)
        heartbeat.stop()
        coroutineScope.cancel("Controller Shutdown")
        cloudLink.stop()
        rabbitMQClient.disconnect()
        cloudCache.connection.sync().flushdb()
        cloudCache.shutdown()
        cloudVault.disconnect()
        console.cleanup()
        workspace.cleanup()

        // Unregister cloud provider.
        ControllerCloudBridge.unregister()

        logger.info { "Finished shutdown" }
        exitProcess(0)
    }

    fun reload() {
        configWrapper.load()
        lang.load()

        // Reload proxy.
        instanceService.proxy()?.let {
            runBlocking {
                it.properties.modify {
                    this[InternalProxyProperties.JOIN_QUEUES] = config.joinQueues
                    this[InternalProxyProperties.TAB_LIST] = config.tabList
                    this[InternalProxyProperties.PING_RESPONSE] = config.pingResponse
                    this[InternalProxyProperties.RESOURCE_PACK] = config.resourcePack
                }
            }
            cloudLink.sendPacketToProxy(ProxyBoundReloadPacket())
        }

        logger.info { "Reloaded all configurations" }
    }

    fun lock(): Result<Unit> = runCatching {
        val lockFile = workspace.mainDirectory.resolve("lock")

        val channel = FileChannel.open(lockFile, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)
        val lock = channel.tryLock()
        if (lock == null) {
            throw RuntimeException("Another instance is already running")
        }

        lockFile.toFile().deleteOnExit()
    }
}
