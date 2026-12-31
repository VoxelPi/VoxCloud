package net.voxelpi.voxcloud.controller.instance

import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import net.voxelpi.event.EventScope
import net.voxelpi.event.on
import net.voxelpi.event.post
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntitySubscription
import net.voxelpi.voxcloud.cloud.api.entity.event.CloudEntityStateEvents
import net.voxelpi.voxcloud.cloud.api.instance.InstanceLifecycleState
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.InstanceProperties
import net.voxelpi.voxcloud.cloud.instance.AbstractCloudInstanceImpl
import net.voxelpi.voxcloud.controller.ControllerApplication
import net.voxelpi.voxcloud.controller.ControllerContextImpl
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactDeployment
import net.voxelpi.voxcloud.controller.api.event.instance.InstanceLifecycleChangeEvent
import net.voxelpi.voxcloud.controller.api.event.instance.InstancePropertyMapUpdateEvent
import net.voxelpi.voxcloud.controller.api.event.instance.InstanceTagSetUpdateEvent
import net.voxelpi.voxcloud.controller.api.instance.ControllerInstance
import net.voxelpi.voxcloud.controller.api.instance.ControllerInstanceConfig
import net.voxelpi.voxcloud.controller.api.instance.InstanceDeploymentOptions
import org.apache.commons.io.file.PathUtils
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import kotlin.io.path.ExperimentalPathApi
import kotlin.io.path.createDirectories
import kotlin.io.path.createLinkPointingTo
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
    override val eventScope: EventScope,
    override val entity: CloudEntitySubscription,
    override val directory: Path,
    override val deploymentOptions: InstanceDeploymentOptions,
    override val port: Int,
    val proxyForwardingSecret: String,
) : AbstractCloudInstanceImpl, ControllerInstance {

    private val logger = KotlinLogging.logger {}

    override val id: CloudId = config.id

    internal val process = ControllerInstanceProcess(this, controller.id.qualifier) { state ->
        lifecycleState = state
    }

    private val deletion = Mutex()
    private var deleted = false
    private var closing = false
    private var installationComplete = false

    override var installedApplication: ArtifactDeployment? = null
        protected set

    private val _installedAddons: MutableList<ArtifactDeployment> = mutableListOf()
    override val installedAddons: List<ArtifactDeployment>
        get() = _installedAddons.toList()

    private var installedTether: Path? = null

    fun applicationPath(): Path? {
        return installedApplication?.path
    }

    @Volatile
    var lifecycleState: InstanceLifecycleState = InstanceLifecycleState.STOPPED
        private set(value) {
            if (field == value) {
                return
            }
            val oldState = field
            field = value

            if (value == InstanceLifecycleState.STARTING || value == InstanceLifecycleState.STOPPED) {
                // Propagate controller caused lifecycle state changes.
                controller.coroutineScope.launch(Dispatchers.IO) {
                    entity.properties[InstanceProperties.LIFECYCLE_STATE] = value
                }
            }

            eventScope.post(InstanceLifecycleChangeEvent(this, oldState, value))
        }

    @Volatile
    var lastHeartbeatTime: Long = System.currentTimeMillis()

    fun acceptLifecycleUpdate(state: InstanceLifecycleState): Boolean = synchronized(process) {
        if (closing || !process.alive) {
            return false
        }
        when (state) {
            InstanceLifecycleState.STARTED -> {
                if (lifecycleState != InstanceLifecycleState.STARTING) {
                    return false
                }
            }
            InstanceLifecycleState.STOPPING -> {
                if (lifecycleState == InstanceLifecycleState.STOPPED) {
                    return false
                }
            }
            else -> return false // Only the process owner can report launch and exit.
        }
        lastHeartbeatTime = System.currentTimeMillis()
        lifecycleState = state
        true
    }

    val addonsDirectory: Path
        get() = directory / when (platform) {
            InstancePlatform.Proxy.Velocity -> "plugins"
            InstancePlatform.Server.Fabric -> "mods"
            InstancePlatform.Server.Paper -> "plugins"
        }

    init {
        entity.on<CloudEntityStateEvents.PropertyMapUpdate> { (val before, val after) ->
            eventScope.post(InstancePropertyMapUpdateEvent(this, before, after))
        }
        entity.on<CloudEntityStateEvents.TagSetUpdate> { (val before, val after) ->
            eventScope.post(InstanceTagSetUpdateEvent(this, before, after))
        }
    }

    /** Install or refresh the instance files. Restarts reuse the current installation. */
    fun prepare(): Result<Unit> = synchronized(process) {
        runCatching {
            check(!closing) { "Instance is being deleted or the controller is shutting down" }
            check(!process.alive) { "Can't prepare running instance" }

            installationComplete = false
            directory.createDirectories()

            // Remove existing artifacts
            cleanupInstanceDir().getOrThrow()

            // Install application.
            installedApplication = controller.artifactService.createArtifactLinkAt(config.application, directory).getOrElse {
                throw IllegalStateException("Failed to install application ${config.application.artifact} @ ${config.application.tag}", it)
            }

            // Install addons.
            addonsDirectory.createDirectories()
            for (addon in config.addons) {
                val installation = controller.artifactService.createArtifactLinkAt(addon, addonsDirectory).getOrElse {
                    throw IllegalStateException("Failed to install addon ${addon.artifact} @ ${addon.tag}", it)
                }
                _installedAddons.add(installation)
            }

            // Install tether addon.
            val tetherJarPath = ControllerApplication.workspace.tetherJar(platform)
            val tetherJarPathDestination = addonsDirectory / tetherJarPath.name
            tetherJarPathDestination.deleteIfExists()
            tetherJarPathDestination.createLinkPointingTo(tetherJarPath)
            installedTether = tetherJarPathDestination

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

            installationComplete = true
            logger.debug { "Prepared instance '${id.name}'" }
        }
    }

    fun start(): Result<Unit> = synchronized(process) {
        runCatching {
            check(!closing) { "Instance is being deleted or the controller is shutting down" }
            check(installationComplete) { "Instance installation is incomplete" }
            process.start()
        }
    }

    fun stop(force: Boolean = false): Result<Unit> = runCatching {
        process.stop(force)
    }

    internal fun cleanup(persistent: Boolean): Result<Unit> = synchronized(process) {
        runCatching {
            closing = true
            process.stop()
            if (persistent) {
                installationComplete = false
                cleanupInstanceDir().getOrThrow()
            }
        }
    }

    private fun cleanupInstanceDir(): Result<Unit> = runCatching {
        // Remove installed application.
        installedApplication?.path?.deleteIfExists()
        installedApplication = null

        // Remove installed tether addon.
        installedTether?.deleteIfExists()
        installedTether = null

        // Remove installed addons.
        for (addon in installedAddons) {
            addon.path.deleteIfExists()
        }
        _installedAddons.clear()
    }

    protected abstract fun unregister()

    /**
     * Deletes the instance.
     * If the instance is currently running, it will be stopped.
     */
    @OptIn(ExperimentalPathApi::class)
    suspend fun delete(): Result<Unit> = deletion.withLock {
        if (deleted) {
            return@withLock Result.success(Unit)
        }
        runCatching {
            synchronized(process) {
                process.stop()
                closing = true
                directory.deleteRecursively()
            }
            entity.destroy()
            unregister()
            deleted = true
        }
    }
}
