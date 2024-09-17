package net.voxelpi.voxcloud.platform.api

import net.voxelpi.voxcloud.platform.api.player.ServicePlayerService
import org.jetbrains.annotations.ApiStatus.Internal

interface VoxCloudPlatform {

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
