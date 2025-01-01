package net.voxelpi.voxcloud.tether.api

import net.voxelpi.voxcloud.cloud.api.CloudNode
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstance
import net.voxelpi.voxcloud.tether.api.player.InstancePlayerService
import org.jetbrains.annotations.ApiStatus.Internal

interface Tether : CloudNode {

    /**
     * The self instance.
     */
    val instance: CloudInstance

    /**
     * The platform player service.
     */
    val instancePlayerService: InstancePlayerService

    companion object {
        private var instance: Tether? = null

        /**
         * Returns the current VoxCloud platform instance.
         */
        fun get(): Tether {
            return instance ?: throw IllegalStateException("No implementation of the VoxCloud platform api is loaded.")
        }

        @Internal
        fun register(instance: Tether) {
            this.instance = instance
        }

        @Internal
        fun unregister() {
            this.instance = null
        }
    }
}
