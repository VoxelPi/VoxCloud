package net.voxelpi.voxcloud.controller

import kotlinx.coroutines.CoroutineScope
import net.voxelpi.voxcloud.cloud.CloudContextImpl
import net.voxelpi.voxcloud.cloud.api.controller.ControllerTags
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategories
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntitySubscription
import net.voxelpi.voxcloud.cloud.api.entity.property.state.MutablePropertyMapState
import net.voxelpi.voxcloud.cloud.api.entity.tag.state.MutableTagSetState
import net.voxelpi.voxcloud.controller.ControllerApplication.cloud
import net.voxelpi.voxcloud.controller.api.ControllerContext
import net.voxelpi.voxcloud.controller.api.link.ControllerCloudLink
import net.voxelpi.voxcloud.controller.artifact.ArtifactServiceImpl
import net.voxelpi.voxcloud.controller.instance.ControllerInstanceServiceImpl
import net.voxelpi.voxcloud.controller.instance.ControllerInstanceTemplateService
import net.voxelpi.voxcloud.controller.player.ControllerPlayerServiceImpl
import kotlin.system.exitProcess

class ControllerContextImpl(
    private val application: ControllerApplication,
    cloud: CloudContextImpl,
    val config: ControllerConfig,
    coroutineScope: CoroutineScope,
    link: ControllerCloudLink,
    workspace: ControllerWorkspace,
) : ControllerContext {

    override val artifactService: ArtifactServiceImpl = ArtifactServiceImpl(
        configDirectory = workspace.artifactConfigDirectory,
        dataDirectory = workspace.artifactsDataDirectory,
    )

    override val playerService: ControllerPlayerServiceImpl = ControllerPlayerServiceImpl(this, cloud.entityService)

    val instanceTemplateService = ControllerInstanceTemplateService(workspace.templatesDirectory)

    override val instanceService: ControllerInstanceServiceImpl = ControllerInstanceServiceImpl(
        application,
        coroutineScope,
        link,
        instanceTemplateService,
        workspace.persistentInstancesDirectory,
        workspace.tempInstancesDirectory,
    )

    override lateinit var entity: CloudEntitySubscription
        private set

    suspend fun init(safeMode: Boolean): Result<Unit> = runCatching {
        // Create the controller entity.
        val initialProperties = MutablePropertyMapState().apply {}
        val initialTags = MutableTagSetState().apply {
            add(ControllerTags.CONTROLLER)
        }
        entity = cloud.entityService.createEntity(CloudEntityCategories.CONTROLLER, ControllerApplication.id, initialProperties, initialTags).getOrElse {
            application.logger.error(it) { "Failed to create controller cloud entity" }
            exitProcess(1)
        }

        playerService.init().getOrThrow()

        // Load artifact service.
        artifactService.load()

        instanceTemplateService.load()
        instanceService.init(safeMode)
    }

    suspend fun cleanup() {
        instanceService.proxy()?.stop()
        for (server in instanceService.servers().values) {
            server.stop()
            if (server.config.persistent) {
                // Cleanup the server if it is persistent.
                // Ephemeral servers are completely deleted, so they do not need to be cleaned up.
                server.cleanup().getOrElse {
                    application.logger.error(it) { "Failed to cleanup instance ${server.id.name}" }
                    continue
                }
            }
        }

        // Destroy the controller entity.
        entity.destroy()
    }
}
