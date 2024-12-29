package net.voxelpi.voxcloud.cloud.service

import io.github.oshai.kotlinlogging.KotlinLogging
import net.voxelpi.voxcloud.cloud.VoxCloud
import net.voxelpi.voxcloud.network.api.NetworkId
import net.voxelpi.voxcloud.network.api.service.NetworkService
import net.voxelpi.voxcloud.network.api.service.ServiceLifecycle
import org.apache.commons.io.file.PathUtils
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.isDirectory
import kotlin.io.path.isRegularFile
import kotlin.io.path.notExists

abstract class CloudService(
    protected val cloud: VoxCloud,
    override val serviceId: NetworkId,
    val template: CloudServiceTemplate,
    val directory: Path,
) : NetworkService {

    private val logger = KotlinLogging.logger {}
    val process: CloudServiceProcess = CloudServiceProcess(cloud.serviceService, this)

    abstract fun applicationPath(): Path

    abstract val config: CloudServiceConfig

    open val platform: CloudServicePlatform
        get() = this.config.platform

    val port: Int
        get() = this.config.port

    var lifecycleState: ServiceLifecycle = ServiceLifecycle.STOPPED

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

        logger.info { "Prepared service '${serviceId.name}'" }
    }

    fun start() {
        process.start()
    }

    fun stop() {
        process.stop()
    }
}
