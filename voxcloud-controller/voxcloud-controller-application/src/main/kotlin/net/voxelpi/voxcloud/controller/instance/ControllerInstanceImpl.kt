package net.voxelpi.voxcloud.controller.instance

import io.github.oshai.kotlinlogging.KotlinLogging
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.InstanceLifecycleState
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.storage.property.MonitoredPropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.tag.MonitoredTagSet
import net.voxelpi.voxcloud.cloud.instance.CloudInstanceImpl
import net.voxelpi.voxcloud.controller.ControllerImpl
import net.voxelpi.voxcloud.controller.api.instance.ControllerInstance
import net.voxelpi.voxcloud.controller.api.instance.ControllerInstanceConfig
import org.apache.commons.io.file.PathUtils
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import kotlin.io.path.ExperimentalPathApi
import kotlin.io.path.createDirectories
import kotlin.io.path.deleteRecursively
import kotlin.io.path.isDirectory
import kotlin.io.path.isRegularFile
import kotlin.io.path.notExists

abstract class ControllerInstanceImpl(
    protected val controller: ControllerImpl,
    config: ControllerInstanceConfig,
    override val directory: Path,
    override val port: Int,
) : CloudInstanceImpl, ControllerInstance {

    private val logger = KotlinLogging.logger {}

    override val id: CloudId = config.id

    val process: ControllerInstanceProcess = ControllerInstanceProcess(controller, controller.instanceService, this)

    abstract override val properties: MonitoredPropertyMap

    abstract override val tags: MonitoredTagSet

    fun applicationPath(): Path {
        return directory.resolve(config.application.filename)
    }

    var lifecycleState: InstanceLifecycleState = InstanceLifecycleState.STOPPED

    var lastHeartbeatTime: Long = System.currentTimeMillis()

    fun prepare() {
        directory.createDirectories()

        // Copy application.
        config.application.copyTo(applicationPath())

        // Copy addons.
        val addonsDirectoryName = when (platform) {
            InstancePlatform.Proxy.Velocity -> "plugins"
            InstancePlatform.Server.Fabric -> "mods"
            InstancePlatform.Server.Paper -> "plugins"
        }
        val addonsDirectory = directory.resolve(addonsDirectoryName)
        addonsDirectory.createDirectories()
        for (addon in config.addons) {
            addon.copyTo(addonsDirectory.resolve(addon.filename))
        }

        // Copy includes.
        for (include in config.includes) {
            val sourcePath = controller.workspace.includesDirectory.resolve(include)
            if (sourcePath.notExists()) {
                logger.warn { "Could not include '$include', because it doesn't exist" }
                continue
            }

            if (sourcePath.isDirectory()) {
                PathUtils.copyDirectory(sourcePath, directory, StandardCopyOption.REPLACE_EXISTING)
            } else if (sourcePath.isRegularFile()) {
                PathUtils.copyFileToDirectory(sourcePath, directory, StandardCopyOption.REPLACE_EXISTING)
            } else {
                logger.warn { "Could not include '$include', invalid file type." }
                continue
            }
        }

        logger.info { "Prepared instance '${id.name}'" }
    }

    fun start() {
        process.start()
    }

    fun stop() {
        process.stop()
    }

    open fun cleanup() {
        properties.cleanup()
        tags.cleanup()
    }

    @OptIn(ExperimentalPathApi::class)
    open fun delete() {
        runCatching { directory.deleteRecursively() }
    }
}
