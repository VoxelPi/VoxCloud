package net.voxelpi.voxcloud.controller.instance

import io.github.oshai.kotlinlogging.KotlinLogging
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstanceLifecycleState
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.controller.CloudControllerImpl
import net.voxelpi.voxcloud.controller.api.instance.ControllerInstance
import org.apache.commons.io.file.PathUtils
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.isDirectory
import kotlin.io.path.isRegularFile
import kotlin.io.path.notExists

abstract class ControllerInstanceImpl(
    protected val controller: CloudControllerImpl,
    override val id: CloudId,
    val template: ControllerInstanceTemplate,
    override val directory: Path,
) : ControllerInstance {

    private val logger = KotlinLogging.logger {}
    val process: ControllerInstanceProcess = ControllerInstanceProcess(controller, controller.instanceService, this)

    fun applicationPath(): Path {
        return directory.resolve(template.application.filename)
    }

    abstract val config: ControllerInstanceConfig

    var lifecycleState: CloudInstanceLifecycleState = CloudInstanceLifecycleState.STOPPED

    var lastHeartbeatTime: Long = System.currentTimeMillis()

    fun prepare() {
        directory.createDirectories()

        // Copy application.
        template.application.copyTo(applicationPath())

        // Copy addons.
        val addonsDirectoryName = when (platform) {
            InstancePlatform.Proxy.Velocity -> "plugins"
            InstancePlatform.Server.Fabric -> "mods"
            InstancePlatform.Server.Paper -> "plugins"
        }
        val addonsDirectory = directory.resolve(addonsDirectoryName)
        addonsDirectory.createDirectories()
        for (addon in template.addons) {
            addon.copyTo(addonsDirectory.resolve(addon.filename))
        }

        // Copy includes.
        for (include in template.includes) {
            val sourcePath = controller.workspace.includesDirectory.resolve(include)
            if (sourcePath.notExists()) {
                logger.warn { "Could not include '$include', because it doesn't exist" }
                continue
            }

            if (sourcePath.isDirectory()) {
                PathUtils.copyDirectory(sourcePath, directory)
            } else if (sourcePath.isRegularFile()) {
                PathUtils.copyFileToDirectory(sourcePath, directory)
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
}
