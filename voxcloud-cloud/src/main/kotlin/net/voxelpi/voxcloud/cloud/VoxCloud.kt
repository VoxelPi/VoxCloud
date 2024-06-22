package net.voxelpi.voxcloud.cloud

import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import net.voxelpi.event.EventScope
import net.voxelpi.event.eventScope
import net.voxelpi.voxcloud.VoxCloudBuildParameters
import net.voxelpi.voxcloud.cloud.command.CloudCommandManager
import net.voxelpi.voxcloud.cloud.console.CloudConsole
import net.voxelpi.voxcloud.cloud.service.CloudServiceGroupService
import net.voxelpi.voxcloud.cloud.service.CloudServiceService
import kotlin.system.exitProcess

object VoxCloud {

    private val logger = KotlinLogging.logger {}

    private val coroutineDispatcher = CloudDispatcher()
    val coroutineScope = CoroutineScope(SupervisorJob() + coroutineDispatcher)

    val eventScope: EventScope = eventScope()

    private val commandManager = CloudCommandManager(this)

    private val console = CloudConsole(this, commandManager)

    val workspaceService = VoxCloudWorkspaceService()

    val serviceGroupService = CloudServiceGroupService(this)

    val serviceService = CloudServiceService(this, serviceGroupService)

    fun start() {
        console.start()

        logger.info { " _____         _____ _           _ " }
        logger.info { "|  |  |___ _ _|     | |___ _ _ _| |   Version: ${VoxCloudBuildParameters.VERSION}" }
        logger.info { "|  |  | . |_'_|   --| | . | | | . |   Commit: ${VoxCloudBuildParameters.GIT_COMMIT}" }
        logger.info { " \\___/|___|_,_|_____|_|___|___|___|   Branch: ${VoxCloudBuildParameters.GIT_BRANCH}" }
        logger.info { "" }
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
        logger.info { "Stopped everything" }
        exitProcess(0)
    }
}
