package net.voxelpi.voxcloud.controller.instance

import io.github.oshai.kotlinlogging.KotlinLogging
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntitySubscription
import net.voxelpi.voxcloud.cloud.api.instance.InstanceLifecycleState
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.instance.AbstractCloudInstanceImpl
import net.voxelpi.voxcloud.controller.ControllerApplication
import net.voxelpi.voxcloud.controller.ControllerContextImpl
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactInstallation
import net.voxelpi.voxcloud.controller.api.instance.ControllerInstance
import net.voxelpi.voxcloud.controller.api.instance.ControllerInstanceConfig
import org.apache.commons.io.file.PathUtils
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import kotlin.io.path.ExperimentalPathApi
import kotlin.io.path.copyTo
import kotlin.io.path.createDirectories
import kotlin.io.path.deleteIfExists
import kotlin.io.path.deleteRecursively
import kotlin.io.path.div
import kotlin.io.path.isDirectory
import kotlin.io.path.isRegularFile
import kotlin.io.path.name
import kotlin.io.path.notExists

abstract class ControllerInstanceImpl(
    protected val controller: ControllerContextImpl,
    config: ControllerInstanceConfig,
    override val entity: CloudEntitySubscription,
    override val directory: Path,
    override val port: Int,
) : AbstractCloudInstanceImpl, ControllerInstance {

    private val logger = KotlinLogging.logger {}

    override val id: CloudId = config.id

    val process: ControllerInstanceProcess = ControllerInstanceProcess(controller, controller.instanceService, this)

    override var installedApplication: ArtifactInstallation? = null
        protected set

    private val _installedAddons: MutableList<ArtifactInstallation> = mutableListOf()
    override val installedAddons: List<ArtifactInstallation>
        get() = _installedAddons.toList()

    fun applicationPath(): Path? {
        return installedApplication?.path
    }

    var lifecycleState: InstanceLifecycleState = InstanceLifecycleState.STOPPED

    var lastHeartbeatTime: Long = System.currentTimeMillis()

    fun prepare(): Result<Unit> = runCatching {
        directory.createDirectories()

        // Remove existing artifacts
        installedApplication?.path?.deleteIfExists()
        installedApplication = null
        for (addon in installedAddons) {
            addon.path.deleteIfExists()
        }
        _installedAddons.clear()

        // Copy application.
        installedApplication = controller.artifactService.copyArtifactToInstance(config.application, directory).getOrElse {
            throw IllegalStateException("Failed to install application ${config.application.artifact} @ ${config.application.tag}", it)
        }

        // Copy addons.
        val addonsDirectoryName = when (platform) {
            InstancePlatform.Proxy.Velocity -> "plugins"
            InstancePlatform.Server.Fabric -> "mods"
            InstancePlatform.Server.Paper -> "plugins"
        }
        val addonsDirectory = directory / addonsDirectoryName
        addonsDirectory.createDirectories()
        for (addon in config.addons) {
            controller.artifactService.copyArtifactToInstance(addon, addonsDirectory).getOrElse {
                throw IllegalStateException("Failed to install addon ${addon.artifact} @ ${addon.tag}", it)
            }
        }

        // Copy tether jar
        val tetherJarPath = ControllerApplication.workspace.tetherJar(platform)
        tetherJarPath.copyTo(addonsDirectory / tetherJarPath.name, overwrite = true)

        // Copy includes.
        for (include in config.includes) {
            val sourcePath = ControllerApplication.workspace.includesDirectory.resolve(include)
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

    suspend fun cleanup() {
        entity.destroy()
    }

    @OptIn(ExperimentalPathApi::class)
    open suspend fun delete() {
        runCatching { directory.deleteRecursively() }
    }
}
