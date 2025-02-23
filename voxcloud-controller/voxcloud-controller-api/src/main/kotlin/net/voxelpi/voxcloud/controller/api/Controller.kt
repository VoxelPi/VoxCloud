package net.voxelpi.voxcloud.controller.api

import net.voxelpi.voxcloud.cloud.api.CloudNode
import net.voxelpi.voxcloud.cloud.api.storage.property.PropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.tag.TagSet
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactService
import net.voxelpi.voxcloud.controller.api.instance.ControllerInstanceService
import net.voxelpi.voxcloud.controller.api.player.ControllerCloudPlayerService
import org.jetbrains.annotations.ApiStatus

public interface Controller : CloudNode {

    public val artifactService: ArtifactService

    public val instanceService: ControllerInstanceService

    public val properties: PropertyMap

    public val tags: TagSet

    /**
     * The controller player service.
     */
    public val cloudPlayerService: ControllerCloudPlayerService

    public companion object {
        private var instance: Controller? = null

        /**
         * Returns the current VoxCloud controller instance.
         */
        public fun get(): Controller {
            return instance ?: throw IllegalStateException("No implementation of the VoxCloud controller API is loaded")
        }

        @ApiStatus.Internal
        public fun register(instance: Controller) {
            CloudNode.register(instance)
            this.instance = instance
        }

        @ApiStatus.Internal
        public fun unregister() {
            this.instance = null
            CloudNode.unregister()
        }
    }
}
