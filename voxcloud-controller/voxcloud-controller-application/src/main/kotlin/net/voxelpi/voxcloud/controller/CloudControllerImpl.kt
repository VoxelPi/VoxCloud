package net.voxelpi.voxcloud.controller

import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import net.voxelpi.event.EventScope
import net.voxelpi.event.eventScope
import net.voxelpi.mclib.api.serialization.configurate.MCLibConfigurateSerializers
import net.voxelpi.mclib.api.storage.ConfigurationWrapper
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.link.protocol.cloudbound.CloudBoundMessagePacket
import net.voxelpi.voxcloud.cloud.cache.RedisCloudCache
import net.voxelpi.voxcloud.cloud.link.RabbitMQClient
import net.voxelpi.voxcloud.cloud.user.profile.MinecraftProfileProviderImpl
import net.voxelpi.voxcloud.cloud.vault.HikariCloudVault
import net.voxelpi.voxcloud.controller.api.CloudController
import net.voxelpi.voxcloud.controller.artifact.ArtifactServiceImpl
import net.voxelpi.voxcloud.controller.command.CloudCommandManager
import net.voxelpi.voxcloud.controller.console.CloudConsole
import net.voxelpi.voxcloud.controller.coroutine.CloudDispatcher
import net.voxelpi.voxcloud.controller.instance.ControllerInstanceServiceImpl
import net.voxelpi.voxcloud.controller.instance.ControllerInstanceTemplateService
import net.voxelpi.voxcloud.controller.instance.server.ControllerServerImpl
import net.voxelpi.voxcloud.controller.link.ControllerHeartbeat
import net.voxelpi.voxcloud.controller.link.RabbitMQControllerLink
import org.spongepowered.configurate.gson.GsonConfigurationLoader
import java.nio.channels.FileChannel
import java.nio.file.StandardOpenOption
import kotlin.system.exitProcess

object CloudControllerImpl : CloudController {

    override val id: CloudId = CloudId.create(CloudId.CLOUD_NAME)

    private val logger = KotlinLogging.logger {}

    val workspace = CloudWorkspace()

    private val configWrapper = ConfigurationWrapper.create<CloudControllerConfiguration>(
        workspace.configDirectory.resolve("config.json"),
        GsonConfigurationLoader.builder(),
        listOf(MCLibConfigurateSerializers.serializers),
    )

    val config: CloudControllerConfiguration
        get() = configWrapper.config

    private val coroutineDispatcher = CloudDispatcher()
    val coroutineScope = CoroutineScope(SupervisorJob() + coroutineDispatcher)

    val eventScope: EventScope = eventScope()

    val instanceTemplateService = ControllerInstanceTemplateService(this)

    private val commandManager = CloudCommandManager(this)

    val console = CloudConsole(this, commandManager)

    val rabbitMQClient = RabbitMQClient("cloud", config.rabbitMQClient)

    override val cloudLink: RabbitMQControllerLink = RabbitMQControllerLink(rabbitMQClient)

    override val cloudCache: RedisCloudCache = RedisCloudCache(config.cache)

    override val cloudVault: HikariCloudVault = HikariCloudVault()

    override val artifactService: ArtifactServiceImpl = ArtifactServiceImpl(this)

    override val instanceService: ControllerInstanceServiceImpl = ControllerInstanceServiceImpl(this, instanceTemplateService)

    override val minecraftProfileProvider: MinecraftProfileProviderImpl = MinecraftProfileProviderImpl(cloudVault)

    val heartbeat: ControllerHeartbeat = ControllerHeartbeat(rabbitMQClient, config.heartbeat, instanceService)

    fun start() {
        console.start()
        console.printHeader()

        // Lock the directory, so that no other controller instance can accidentally be started.
        lock().onFailure {
            logger.error { "Another instance of the cloud controller is already running is this directory." }
            exitProcess(1)
        }

        workspace.setup()

        // Start RabbitMQ client.
        rabbitMQClient.connect().onFailure {
            logger.error { "Failed to connect to RabbitMQ server" }

            workspace.cleanup()
            exitProcess(1)
        }
        logger.info { "Connected to RabbitMQ server" }

        // Start cloud link.
        cloudLink.registerHandler { packet: CloudBoundMessagePacket ->
            logger.info { "Received message via link: '${packet.message}'" }
        }
        cloudLink.start().onFailure {
            logger.error(it) { "Failed to start controller cloud link" }

            rabbitMQClient.disconnect()
            workspace.cleanup()
            logger.info { "Finished shutdown" }
            exitProcess(1)
        }
        logger.info { "Started cloud link" }

        // Connect to the cloud cache.
        cloudCache.connect().onFailure {
            logger.error { "Failed to connect to cloud cache database" }

            cloudLink.stop()
            rabbitMQClient.disconnect()
            workspace.cleanup()
            logger.info { "Finished shutdown" }
            exitProcess(1)
        }
        logger.info { "Connected to cloud cache database" }

        // Connect to the cloud vault.
        cloudVault.connect(config.vault).onFailure {
            logger.error { "Failed to connect to cloud vault database. ${it.message}" }

            cloudCache.shutdown()
            cloudLink.stop()
            rabbitMQClient.disconnect()
            workspace.cleanup()
            logger.info { "Finished shutdown" }
            exitProcess(1)
        }
        logger.info { "Connected to cloud vault database" }

        // Load artifact service.
        artifactService.load()

        instanceTemplateService.load().onFailure {
            return
        }

        instanceService.init()

        // Start heartbeat
        heartbeat.start()

        while (true) {
            coroutineDispatcher.executor.runTasks()
            Thread.sleep(10)
        }
    }

    fun stop() {
        instanceService.proxy().stop()
        instanceService.servers().forEach(ControllerServerImpl::stop)
        heartbeat.stop()
        cloudLink.stop()
        rabbitMQClient.disconnect()
        cloudCache.shutdown()
        cloudVault.disconnect()
        workspace.cleanup()
        logger.info { "Finished shutdown" }
        exitProcess(0)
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
