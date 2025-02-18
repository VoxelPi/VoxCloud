package net.voxelpi.voxcloud.controller.api

import net.voxelpi.voxcloud.cloud.api.CloudNode
import net.voxelpi.voxcloud.cloud.api.storage.property.MutablePropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.tag.TagSet
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactService
import net.voxelpi.voxcloud.controller.api.instance.ControllerInstanceService
import org.jetbrains.annotations.ApiStatus

public interface CloudController : CloudNode {

    public val artifactService: ArtifactService

    public val instanceService: ControllerInstanceService

    public val properties: MutablePropertyMap

    public val tags: TagSet

    public companion object {
        private var instance: CloudController? = null

        /**
         * Returns the current VoxCloud controller instance.
         */
        public fun get(): CloudController {
            return instance ?: throw IllegalStateException("No implementation of the VoxCloud controller API is loaded")
        }

        @ApiStatus.Internal
        public fun register(instance: CloudController) {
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
