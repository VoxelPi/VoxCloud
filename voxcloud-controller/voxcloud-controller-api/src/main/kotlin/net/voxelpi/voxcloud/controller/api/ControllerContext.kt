package net.voxelpi.voxcloud.controller.api

import kotlinx.coroutines.CoroutineScope
import net.voxelpi.event.EventScope
import net.voxelpi.event.EventScopeProvider
import net.voxelpi.voxcloud.cloud.api.entity.wrapper.CloudEntityWrapper
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactService
import net.voxelpi.voxcloud.controller.api.instance.ControllerInstanceService
import net.voxelpi.voxcloud.controller.api.player.ControllerPlayerService

public interface ControllerContext : CloudEntityWrapper, EventScopeProvider {

    /**
     * The coroutine scope of the controller.
     */
    public val coroutineScope: CoroutineScope

    /**
     * The event scope of the controller.
     */
    override val eventScope: EventScope

    /**
     * The artifact service of the controller.
     */
    public val artifactService: ArtifactService

    /**
     * The player service of the controller.
     */
    public val playerService: ControllerPlayerService

    /**
     * The instance service of the controller.
     */
    public val instanceService: ControllerInstanceService
}
