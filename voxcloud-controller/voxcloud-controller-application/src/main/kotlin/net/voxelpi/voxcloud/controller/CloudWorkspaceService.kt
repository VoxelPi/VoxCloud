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

    val servicesDirectory = mainDirectory.resolve("services")

    val tempServicesDirectory = servicesDirectory.resolve("temp")

    val persistentServicesDirectory = servicesDirectory.resolve("persistent")

    fun setup() {
        try {
            if (tempServicesDirectory.exists()) {
                PathUtils.deleteDirectory(tempServicesDirectory)
            }

            mainDirectory.createDirectories()
            configDirectory.createDirectories()
            templatesDirectory.createDirectories()
            dataDirectory.createDirectories()
            includesDirectory.createDirectories()
            applicationDirectory.createDirectories()
            servicesDirectory.createDirectories()
            tempServicesDirectory.createDirectories()
            persistentServicesDirectory.createDirectories()
        } catch (exception: IOException) {
            logger.error(exception) { "Unable to create directories" }
            return
        }
    }

    fun cleanup() {
        try {
            if (tempServicesDirectory.exists()) {
                PathUtils.deleteDirectory(tempServicesDirectory)
            }
        } catch (exception: IOException) {
            logger.error(exception) { "Unable to cleanup directories" }
            return
        }
    }
}
