package net.voxelpi.voxcloud.controller.instance

import io.github.oshai.kotlinlogging.KotlinLogging
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstance
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstanceLifecycleState
import net.voxelpi.voxcloud.controller.CloudControllerImpl
import org.apache.commons.io.file.PathUtils
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.isDirectory
import kotlin.io.path.isRegularFile
import kotlin.io.path.notExists

abstract class ControllerInstance(
    protected val cloud: CloudControllerImpl,
    override val id: CloudId,
    val template: ControllerInstanceTemplate,
    val directory: Path,
) : CloudInstance {

    private val logger = KotlinLogging.logger {}
    val process: ControllerInstanceProcess = ControllerInstanceProcess(cloud.instanceService, this)

    abstract fun applicationPath(): Path

    abstract val config: ControllerInstanceConfig

    open val platform: ControllerInstancePlatform
        get() = this.config.platform

    val port: Int
        get() = this.config.port

    var lifecycleState: CloudInstanceLifecycleState = CloudInstanceLifecycleState.STOPPED

    var lastHeartbeatTime: Long = System.currentTimeMillis()

    fun prepare() {
        directory.createDirectories()

        // Copy includes.
        for (include in template.includes) {
            val sourcePath = cloud.workspaceService.includesDirectory.resolve(include)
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
