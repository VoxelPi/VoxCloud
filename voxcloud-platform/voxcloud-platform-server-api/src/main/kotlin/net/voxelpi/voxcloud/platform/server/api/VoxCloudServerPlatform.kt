package net.voxelpi.voxcloud.platform.server.api

import net.voxelpi.voxcloud.network.api.service.server.NetworkServer
import net.voxelpi.voxcloud.platform.api.VoxCloudPlatform
import net.voxelpi.voxcloud.platform.server.api.player.ServerPlayerService
import org.jetbrains.annotations.ApiStatus.Internal

interface VoxCloudServerPlatform : VoxCloudPlatform {

    override val service: NetworkServer

    override val platformPlayerService: ServerPlayerService

    companion object {
        private var instance: VoxCloudServerPlatform? = null

        /**
         * Returns the current VoxCloud platform instance.
         */
        fun get(): VoxCloudServerPlatform {
            return instance ?: throw IllegalStateException("No implementation of the VoxCloud server platform api is loaded.")
        }

        @Internal
        fun register(instance: VoxCloudServerPlatform) {
            VoxCloudPlatform.register(instance)
            this.instance = instance
        }

        @Internal
        fun unregister() {
            VoxCloudPlatform.unregister()
            this.instance = null
        }
    }
}
