package net.voxelpi.voxcloud.cloud

import io.github.oshai.kotlinlogging.KotlinLogging
import net.voxelpi.voxcloud.VoxCloudBuildParameters

class VoxCloud {

    private val logger = KotlinLogging.logger {}

    private val console = VoxCloudConsole()

    private val workspaceService = VoxCloudWorkspaceService()

    fun start() {
        console.start()

        logger.info { " _____         _____ _           _ " }
        logger.info { "|  |  |___ _ _|     | |___ _ _ _| |   Version: ${VoxCloudBuildParameters.VERSION}" }
        logger.info { "|  |  | . |_'_|   --| | . | | | . |   Commit: ${VoxCloudBuildParameters.GIT_COMMIT}" }
        logger.info { " \\___/|___|_,_|_____|_|___|___|___|   Branch: ${VoxCloudBuildParameters.GIT_BRANCH}" }
        logger.info { "" }
        logger.info { "Starting cloud..." }

        workspaceService.setup()

        while (true) {
            Thread.sleep(10)
        }
    }
}
