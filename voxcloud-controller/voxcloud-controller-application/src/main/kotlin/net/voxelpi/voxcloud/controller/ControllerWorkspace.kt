package net.voxelpi.voxcloud.controller

import io.github.oshai.kotlinlogging.KotlinLogging
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import org.apache.commons.io.file.PathUtils
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.nio.file.StandardCopyOption
import kotlin.io.path.createDirectories
import kotlin.io.path.div
import kotlin.io.path.exists

class ControllerWorkspace {

    private val logger = KotlinLogging.logger {}

    val mainDirectory: Path = Paths.get(".").toAbsolutePath().normalize()

    val configDirectory: Path = mainDirectory / "config"

    val artifactConfigDirectory: Path = configDirectory / "artifacts"

    val templatesDirectory: Path = configDirectory / "templates"

    val serverTemplatesDirectory: Path = templatesDirectory / "servers"

    val dataDirectory: Path = mainDirectory / "data"

    val artifactsDataDirectory: Path = dataDirectory / "artifacts"

    val includesDirectory: Path = dataDirectory / "includes"

    val instancesDirectory: Path = mainDirectory / "instances"

    val tempInstancesDirectory: Path = instancesDirectory / "temp"

    val persistentInstancesDirectory: Path = instancesDirectory / "persistent"

    val tetherCacheDirectory: Path = dataDirectory / "tethers"

    fun setup() {
        // Remove previous temp directories.
        cleanup()

        try {
            // Create folder structure.
            mainDirectory.createDirectories()
            configDirectory.createDirectories()
            artifactConfigDirectory.createDirectories()
            templatesDirectory.createDirectories()
            serverTemplatesDirectory.createDirectories()
            dataDirectory.createDirectories()
            artifactsDataDirectory.createDirectories()
            includesDirectory.createDirectories()
            instancesDirectory.createDirectories()
            tempInstancesDirectory.createDirectories()
            persistentInstancesDirectory.createDirectories()
            tetherCacheDirectory.createDirectories()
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

    /**
     * Copies the bundled tether artifacts into the temp directory.
     */
    fun loadTetherJars(): Result<Unit> = runCatching {
        for (platform in InstancePlatform.values()) {
            val id = platform.id
            val resource = Thread.currentThread().contextClassLoader.getResourceAsStream("tethers/voxcloud-tether-$id.jar")
                ?: throw IllegalStateException("Could not find tether for platform $id")
            val file = tetherJar(platform)
            resource.use { input ->
                Files.copy(input, file, StandardCopyOption.REPLACE_EXISTING)
            }
        }
    }

    fun tetherJar(platform: InstancePlatform): Path {
        return tetherCacheDirectory / "voxcloud-tether-${platform.id}.jar"
    }
}
