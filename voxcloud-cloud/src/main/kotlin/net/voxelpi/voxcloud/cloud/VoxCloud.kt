package net.voxelpi.voxcloud.cloud

import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import net.voxelpi.voxcloud.VoxCloudBuildParameters
import net.voxelpi.voxcloud.cloud.service.CloudServiceGroupService
import net.voxelpi.voxcloud.cloud.service.CloudServiceService
import net.voxelpi.voxcloud.cloud.util.PaperMCDownloadsAPI

class VoxCloud {

    private val logger = KotlinLogging.logger {}

    private val console = VoxCloudConsole()

    val workspaceService = VoxCloudWorkspaceService()

    val serviceGroupService = CloudServiceGroupService(this)

    val serviceService = CloudServiceService()

    fun start() {
        console.start()

        logger.info { " _____         _____ _           _ " }
        logger.info { "|  |  |___ _ _|     | |___ _ _ _| |   Version: ${VoxCloudBuildParameters.VERSION}" }
        logger.info { "|  |  | . |_'_|   --| | . | | | . |   Commit: ${VoxCloudBuildParameters.GIT_COMMIT}" }
        logger.info { " \\___/|___|_,_|_____|_|___|___|___|   Branch: ${VoxCloudBuildParameters.GIT_BRANCH}" }
        logger.info { "" }
        logger.info { "Starting cloud..." }

        workspaceService.setup()

        runBlocking {
            launch {
                PaperMCDownloadsAPI.installLatestVersion(
                    project = PaperMCDownloadsAPI.Projects.PAPER,
                    version = "1.20.2",
                    download = "application",
                    directory = workspaceService.downloadsDirectory.resolve("paper")
                )
            }
            launch {
                PaperMCDownloadsAPI.installLatestVersion(
                    project = PaperMCDownloadsAPI.Projects.VELOCITY,
                    version = "3.2.0-SNAPSHOT",
                    download = "application",
                    directory = workspaceService.downloadsDirectory.resolve("velocity")
                )
            }
        }

        serviceGroupService.load().onFailure {
            return
        }

        while (true) {
            Thread.sleep(10)
        }
    }
}
