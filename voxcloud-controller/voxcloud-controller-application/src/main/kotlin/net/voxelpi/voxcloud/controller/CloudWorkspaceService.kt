package net.voxelpi.voxcloud.controller

import io.github.oshai.kotlinlogging.KotlinLogging
import org.apache.commons.io.file.PathUtils
import java.io.IOException
import java.nio.file.Paths
import kotlin.io.path.createDirectories
import kotlin.io.path.exists

class CloudWorkspaceService {

    private val logger = KotlinLogging.logger {}

    val mainDirectory = Paths.get(".").toAbsolutePath().normalize()

    val configDirectory = mainDirectory.resolve("config")

    val templatesDirectory = configDirectory.resolve("templates")

    val dataDirectory = mainDirectory.resolve("data")

    val includesDirectory = dataDirectory.resolve("includes")

    val applicationDirectory = dataDirectory.resolve("applications")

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
            templatesDirectory.createDirectories()
            dataDirectory.createDirectories()
            includesDirectory.createDirectories()
            applicationDirectory.createDirectories()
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
