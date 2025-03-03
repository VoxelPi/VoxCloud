package net.voxelpi.voxcloud.controller.api

import net.voxelpi.voxcloud.cloud.api.CloudNode
import net.voxelpi.voxcloud.cloud.api.storage.property.PropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.tag.TagSet
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactService
import net.voxelpi.voxcloud.controller.api.instance.ControllerInstanceService
import net.voxelpi.voxcloud.controller.api.link.ControllerCloudLink
import net.voxelpi.voxcloud.controller.api.player.ControllerCloudPlayerService

public interface Controller : CloudNode {

    override val cloudLink: ControllerCloudLink

    public val artifactService: ArtifactService

    public val instanceService: ControllerInstanceService

    public val properties: PropertyMap

    public val tags: TagSet

    /**
     * The controller player service.
     */
    public val cloudPlayerService: ControllerCloudPlayerService

    public companion object {

        /**
         * Returns the current VoxCloud controller instance.
         */
        public fun get(): Controller {
            return ControllerCloudProvider.controller
        }
    }
}
