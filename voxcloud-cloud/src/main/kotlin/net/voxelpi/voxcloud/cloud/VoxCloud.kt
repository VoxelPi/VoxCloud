package net.voxelpi.voxcloud.cloud

import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import net.voxelpi.event.EventScope
import net.voxelpi.event.eventScope
import net.voxelpi.voxcloud.cloud.application.ServiceApplicationService
import net.voxelpi.voxcloud.cloud.command.CloudCommandManager
import net.voxelpi.voxcloud.cloud.console.CloudConsole
import net.voxelpi.voxcloud.cloud.coroutine.CloudDispatcher
import net.voxelpi.voxcloud.cloud.service.CloudServiceService
import net.voxelpi.voxcloud.cloud.service.CloudServiceTemplateService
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

    val applicationService = ServiceApplicationService(this)

    val serviceGroupService = CloudServiceTemplateService(this)

    val serviceService = CloudServiceService(this, serviceGroupService)

    private val commandManager = CloudCommandManager(this)

    val console = CloudConsole(this, commandManager)

    fun start() {
        console.start()
        console.printHeader()

        logger.info { "Starting cloud..." }

        workspaceService.setup()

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
        logger.info { "Finished shutdown" }
        exitProcess(0)
    }
}
