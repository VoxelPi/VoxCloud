package net.voxelpi.voxcloud.tether.api

import net.voxelpi.voxcloud.cloud.api.CloudNode
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstance
import org.jetbrains.annotations.ApiStatus

public interface Tether : CloudNode {

    /**
     * The instance of this tether.
     */
    public val instance: CloudInstance

    public companion object {
        private var instance: Tether? = null

        /**
         * Returns the current VoxCloud tether instance.
         */
        public fun get(): Tether {
            return instance ?: throw IllegalStateException("No implementation of the VoxCloud tether api is loaded.")
        }

        @ApiStatus.Internal
        public fun register(instance: Tether) {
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
