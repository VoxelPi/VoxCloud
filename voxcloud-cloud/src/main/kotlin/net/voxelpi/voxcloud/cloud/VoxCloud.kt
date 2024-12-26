package net.voxelpi.voxcloud.cloud

import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import net.voxelpi.event.EventScope
import net.voxelpi.event.eventScope
import net.voxelpi.voxcloud.cloud.application.CloudApplicationService
import net.voxelpi.voxcloud.cloud.command.CloudCommandManager
import net.voxelpi.voxcloud.cloud.console.CloudConsole
import net.voxelpi.voxcloud.cloud.coroutine.CloudDispatcher
import net.voxelpi.voxcloud.cloud.link.RabbitMQCloudLinkReceiver
import net.voxelpi.voxcloud.cloud.service.CloudServiceService
import net.voxelpi.voxcloud.cloud.service.CloudServiceTemplateService
import net.voxelpi.voxcloud.network.link.RabbitMQClient
import net.voxelpi.voxcloud.network.link.RabbitMQLinkService
import kotlin.system.exitProcess

object VoxCloud {

    private val logger = KotlinLogging.logger {}

    val config: VoxCloudConfiguration = VoxCloudConfiguration(
        port = 18080,
        serverPortsStart = 18081,
    )

    private val coroutineDispatcher = CloudDispatcher()
    val coroutineScope = CoroutineScope(SupervisorJob() + coroutineDispatcher)

    val eventScope: EventScope = eventScope()

    val workspaceService = VoxCloudWorkspaceService()

    val applicationService = CloudApplicationService(this)

    val serviceGroupService = CloudServiceTemplateService(this)

    val serviceService = CloudServiceService(this, serviceGroupService)

    private val commandManager = CloudCommandManager(this)

    val console = CloudConsole(this, commandManager)

    val rabbitMQClient = RabbitMQClient(
        "cloud",
        RabbitMQClient.Config(),
    )

    private val linkService = RabbitMQLinkService(rabbitMQClient)
    private val linkReceiver = RabbitMQCloudLinkReceiver(rabbitMQClient)

    fun start() {
        console.start()
        console.printHeader()

        logger.info { "Starting cloud..." }

        workspaceService.setup()

        rabbitMQClient.connect().onFailure {
            logger.error(it) { "Failed to connect to RabbitMQ server" }

            workspaceService.cleanup()
            exitProcess(1)
        }
        linkService.start().onFailure {
            logger.error(it) { "Failed to start cloud link service" }

            rabbitMQClient.disconnect()
            workspaceService.cleanup()
            exitProcess(1)
        }
        linkReceiver.start().onFailure {
            logger.error(it) { "Failed to start cloud link receiver" }

            linkService.stop()
            rabbitMQClient.disconnect()
            workspaceService.cleanup()
            exitProcess(1)
        }

//        runBlocking {
//            launch {
//                PaperMCDownloadsAPI.installLatestVersion(
//                    project = PaperMCDownloadsAPI.Projects.PAPER,
//                    version = "1.20.2",
//                    download = "application",
//                    directory = workspaceService.downloadsDirectory.resolve("paper")
//                )
//            }
//            launch {
//                PaperMCDownloadsAPI.installLatestVersion(
//                    project = PaperMCDownloadsAPI.Projects.VELOCITY,
//                    version = "3.2.0-SNAPSHOT",
//                    download = "application",
//                    directory = workspaceService.downloadsDirectory.resolve("velocity")
//                )
//            }
//        }

        serviceGroupService.load().onFailure {
            return
        }

        serviceService.init()

        while (true) {
            coroutineDispatcher.executor.runTasks()
            Thread.sleep(10)
        }
    }

    fun stop() {
        serviceService.proxy().stop()
        workspaceService.cleanup()
        linkService.stop()
        linkReceiver.stop()
        rabbitMQClient.disconnect()
        logger.info { "Finished shutdown" }
        exitProcess(0)
    }
}
