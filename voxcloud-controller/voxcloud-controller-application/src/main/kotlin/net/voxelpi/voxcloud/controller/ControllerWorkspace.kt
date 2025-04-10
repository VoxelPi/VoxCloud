package net.voxelpi.voxcloud.controller

import io.github.oshai.kotlinlogging.KotlinLogging
import org.apache.commons.io.file.PathUtils
import java.io.IOException
import java.nio.file.Paths
import kotlin.io.path.createDirectories
import kotlin.io.path.exists

class ControllerWorkspace {

    private val logger = KotlinLogging.logger {}

    val mainDirectory = Paths.get(".").toAbsolutePath().normalize()

    val configDirectory = mainDirectory.resolve("config")

    val artifactConfigDirectory = configDirectory.resolve("artifacts")

    val serverTemplatesDirectory = configDirectory.resolve("servers")

    val dataDirectory = mainDirectory.resolve("data")

    val includesDirectory = dataDirectory.resolve("includes")

    val artifactsDataDirectory = dataDirectory.resolve("artifacts")

    val instancesDirectory = mainDirectory.resolve("instances")

    val tempInstancesDirectory = instancesDirectory.resolve("temp")

    val persistentInstancesDirectory = instancesDirectory.resolve("persistent")

    fun setup() {
        try {
            if (tempInstancesDirectory.exists()) {
                PathUtils.deleteDirectory(tempInstancesDirectory)
            }

            mainDirectory.createDirectories()
            configDirectory.createDirectories()
            artifactConfigDirectory.createDirectories()
            serverTemplatesDirectory.createDirectories()
            dataDirectory.createDirectories()
            includesDirectory.createDirectories()
            artifactsDataDirectory.createDirectories()
            instancesDirectory.createDirectories()
            tempInstancesDirectory.createDirectories()
            persistentInstancesDirectory.createDirectories()
        } catch (exception: IOException) {
            logger.error(exception) { "Unable to create directories" }
            return
        }
    }

    fun cleanup() {
        try {
            if (tempInstancesDirectory.exists()) {
                PathUtils.deleteDirectory(tempInstancesDirectory)
            }
        } catch (exception: IOException) {
            logger.error(exception) { "Unable to cleanup directories" }
            return
        }
    }
}
