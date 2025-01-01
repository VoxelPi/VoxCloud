package net.voxelpi.voxcloud.tether.api

import net.voxelpi.voxcloud.cloud.api.CloudNode
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstance
import net.voxelpi.voxcloud.tether.api.player.InstancePlayerService
import org.jetbrains.annotations.ApiStatus

public interface Tether : CloudNode {

    /**
     * The instance of this tether.
     */
    public val instance: CloudInstance

    /**
     * The instance player service.
     */
    public val instancePlayerService: InstancePlayerService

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
            this.instance = instance
        }

        @ApiStatus.Internal
        public fun unregister() {
            this.instance = null
        }
    }
}
