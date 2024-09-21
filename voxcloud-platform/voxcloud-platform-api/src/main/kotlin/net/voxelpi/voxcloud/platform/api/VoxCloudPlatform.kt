package net.voxelpi.voxcloud.platform.api

import net.voxelpi.voxcloud.network.api.service.NetworkService
import net.voxelpi.voxcloud.platform.api.player.ServicePlayerService
import org.jetbrains.annotations.ApiStatus.Internal

interface VoxCloudPlatform {

    /**
     * The current service instance.
     */
    val service: NetworkService

    /**
     * The platform player service.
     */
    val platformPlayerService: ServicePlayerService

    companion object {
        private var instance: VoxCloudPlatform? = null

        /**
         * Returns the current VoxCloud platform instance.
         */
        fun get(): VoxCloudPlatform {
            return instance ?: throw IllegalStateException("No implementation of the VoxCloud platform api is loaded.")
        }

        @Internal
        fun register(instance: VoxCloudPlatform) {
            this.instance = instance
        }

        @Internal
        fun unregister() {
            this.instance = null
        }
    }
}
