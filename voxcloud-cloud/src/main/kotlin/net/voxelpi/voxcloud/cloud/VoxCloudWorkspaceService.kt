package net.voxelpi.voxcloud.cloud

import io.github.oshai.kotlinlogging.KotlinLogging
import java.io.IOException
import java.nio.file.Paths
import kotlin.io.path.createDirectories

class VoxCloudWorkspaceService {

    private val logger = KotlinLogging.logger {}

    val mainDirectory = Paths.get(".").toAbsolutePath().normalize()

    val configDirectory = mainDirectory.resolve("config")

    val dataDirectory = mainDirectory.resolve("data")

    val downloadsDirectory = dataDirectory.resolve("downloads")

    val tempDirectory = mainDirectory.resolve("temp")

    fun setup() {
        try {
            mainDirectory.createDirectories()
            configDirectory.createDirectories()
            dataDirectory.createDirectories()
            downloadsDirectory.createDirectories()
            tempDirectory.createDirectories()
        } catch (exception: IOException) {
            logger.error(exception) { "Unable to create directories" }
            return
        }
    }
}
