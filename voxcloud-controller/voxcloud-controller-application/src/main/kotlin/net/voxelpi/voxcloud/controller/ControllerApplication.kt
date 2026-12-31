package net.voxelpi.voxcloud.controller

import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import net.voxelpi.mclib.api.serialization.configurate.MCLibConfigurateSerializers
import net.voxelpi.mclib.api.storage.ConfigurateWrapper
import net.voxelpi.mclib.api.storage.ConfigurationWrapper
import net.voxelpi.voxcloud.cloud.CloudContextImpl
import net.voxelpi.voxcloud.cloud.NodeImpl
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.serialization.configurate.VoxCloudConfigurateSerializers
import net.voxelpi.voxcloud.cloud.cache.RedisCloudCache
import net.voxelpi.voxcloud.cloud.instance.proxy.InternalProxyProperties
import net.voxelpi.voxcloud.cloud.link.RabbitMQClient
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.CloudBoundShutdownPacket
import net.voxelpi.voxcloud.cloud.link.protocol.proxybound.ProxyBoundReloadPacket
import net.voxelpi.voxcloud.cloud.message.CloudMessageService
import net.voxelpi.voxcloud.cloud.vault.HikariCloudVault
import net.voxelpi.voxcloud.controller.api.Controller
import net.voxelpi.voxcloud.controller.api.ControllerCloudBridge
import net.voxelpi.voxcloud.controller.command.CloudCommandManager
import net.voxelpi.voxcloud.controller.console.CloudConsole
import net.voxelpi.voxcloud.controller.coroutine.CloudDispatcher
import net.voxelpi.voxcloud.controller.link.ControllerHeartbeat
import net.voxelpi.voxcloud.controller.link.RabbitMQControllerCloudLink
import org.spongepowered.configurate.gson.GsonConfigurationLoader
import java.nio.channels.FileChannel
import java.nio.file.StandardOpenOption
import kotlin.system.exitProcess

object ControllerApplication : NodeImpl(), Controller {

    // Create a new id for the controller
    override val id: CloudId = CloudId.create(CloudId.CONTROLLER_NAME)

    val logger = KotlinLogging.logger {}

    val workspace = ControllerWorkspace()

    // Keep the channel open until process exit. The OS releases its lock even after a crash.
    private lateinit var lockChannel: FileChannel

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

    private val commandManager = CloudCommandManager(this)

    val console = CloudConsole(this, commandManager)

    val rabbitMQClient = RabbitMQClient("cloud", config.rabbitMQClient)

    override val link: RabbitMQControllerCloudLink = RabbitMQControllerCloudLink(id, rabbitMQClient)

    override val cache: RedisCloudCache = RedisCloudCache(config.cache)

    override val vault: HikariCloudVault = HikariCloudVault(id)

    override val cloud: CloudContextImpl = CloudContextImpl(cache, link, vault, coroutineScope)

    override val controller: ControllerContextImpl = ControllerContextImpl(this, cloud, config, link, workspace, coroutineScope)

    val heartbeat: ControllerHeartbeat = ControllerHeartbeat(rabbitMQClient, config.heartbeat, controller.instanceService)

    @Volatile
    var running: Boolean = false
        private set

    fun start(options: ControllerOptions) {
        running = true
        console.start()
        console.printHeader()
        if (options.safeMode) {
            logger.warn { "Controller is starting in safe mode" }
        }

        // Lock the directory, so that no other controller instance can accidentally be started.
        lock().onFailure {
            logger.error { "Another instance of the cloud is already running in ${workspace.mainDirectory}" }
            console.cleanup()
            exitProcess(1)
        }

        // Register cloud provider.
        ControllerCloudBridge.register(this)

        // Setup to workspace directory.
        workspace.setup()
        workspace.loadTetherJars().onFailure {
            logger.error(it) { "Unable to load tether jars" }

            workspace.cleanup()
            console.cleanup()
            exitProcess(1)
        }

        // Start RabbitMQ client.
        rabbitMQClient.connect().onFailure {
            logger.error { "Failed to connect to cloud messaging broker" }

            workspace.cleanup()
            console.cleanup()
            exitProcess(1)
        }
        logger.info { "Connected to cloud messaging broker" }

        // Connect to the cloud cache.
        cache.connect().onFailure {
            logger.error { "Failed to connect to cloud cache database" }

            rabbitMQClient.disconnect()
            workspace.cleanup()
            console.cleanup()
            exitProcess(1)
        }
        cache.connection.sync().configSet("notify-keyspace-events", "AK")
        cache.connection.sync().flushdb()
        logger.info { "Connected to cloud cache database" }

        // Connect to the cloud vault.
        vault.connect(config.vault).onFailure {
            logger.error { "Failed to connect to cloud vault database. ${it.message}" }

            cache.shutdown()
            rabbitMQClient.disconnect()
            workspace.cleanup()
            console.cleanup()
            exitProcess(1)
        }
        logger.info { "Connected to cloud vault database" }

        // Start cloud link.
        link.start().onFailure {
            logger.error(it) { "Failed to start controller cloud link" }

            vault.disconnect()
            cache.shutdown()
            rabbitMQClient.disconnect()
            workspace.cleanup()
            console.cleanup()
            exitProcess(1)
        }
        logger.info { "Started cloud link" }

        // Initialize the cloud context.
        runBlocking { cloud.init() }.getOrThrow()
        logger.info { "Loaded ${cloud.userService.userIdentities().size} users" }
        logger.debug { "Created cloud context" }

        // Initialize the controller context.
        runBlocking { controller.init(options.safeMode) }.getOrThrow()
        logger.debug { "Created controller context" }

        // Start heartbeat
        heartbeat.start()

        while (running) {
            coroutineDispatcher.executor.runTasks()
            Thread.sleep(10)
        }

        shutdown()
    }

    fun stop() {
        running = false
    }

    private fun shutdown() {
        console.stopping()

        // Send shutdown packet to all cloud nodes.
        link.sendPacketToCloud(CloudBoundShutdownPacket("shutdown"))

        // Stop services.
        heartbeat.stop()
        val stopped = runBlocking { controller.cleanup() }
        cloud.cleanup()

        // Cleanup resources.
        coroutineScope.cancel("Controller Shutdown")
        link.stop()
        rabbitMQClient.disconnect()
        cache.connection.sync().flushdb()
        cache.shutdown()
        vault.disconnect()
        if (stopped) {
            workspace.cleanup()
        }

        // Unregister cloud provider.
        ControllerCloudBridge.unregister()

        logger.info { "Finished shutdown" }

        console.cleanup()
        exitProcess(0)
    }

    fun reload() {
        configWrapper.load()
        lang.load()

        // Reload proxy.
        controller.instanceService.proxy()?.let {
            runBlocking {
                it.properties.modify {
                    this[InternalProxyProperties.JOIN_QUEUES] = config.joinQueues
                    this[InternalProxyProperties.TAB_LIST] = config.tabList
                    this[InternalProxyProperties.PING_RESPONSE] = config.pingResponse
                    this[InternalProxyProperties.RESOURCE_PACK] = config.resourcePack
                }
            }
            link.sendPacketToProxy(ProxyBoundReloadPacket())
        }

        logger.info { "Reloaded all configurations" }
    }

    fun lock(): Result<Unit> = runCatching {
        val lockFile = workspace.mainDirectory.resolve("lock")

        // Keep the file in place so every process locks the same file.
        val channel = FileChannel.open(lockFile, StandardOpenOption.CREATE, StandardOpenOption.WRITE)
        try {
            checkNotNull(channel.tryLock()) { "Another controller is already running in this directory" }
            lockChannel = channel
        } catch (failure: Throwable) {
            channel.close()
            throw failure
        }
    }
}
