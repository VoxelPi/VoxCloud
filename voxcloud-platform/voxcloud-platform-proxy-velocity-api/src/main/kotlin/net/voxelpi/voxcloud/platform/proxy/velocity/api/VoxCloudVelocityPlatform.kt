package net.voxelpi.voxcloud.platform.proxy.velocity.api

import net.voxelpi.voxcloud.platform.proxy.api.VoxCloudProxyPlatform
import net.voxelpi.voxcloud.platform.proxy.velocity.api.player.VelocityPlayerService
import org.jetbrains.annotations.ApiStatus.Internal

interface VoxCloudVelocityPlatform : VoxCloudProxyPlatform {

    override val platformPlayerService: VelocityPlayerService

    companion object {
        private var instance: VoxCloudVelocityPlatform? = null

        /**
         * Returns the current VoxCloud platform instance.
         */
        fun get(): VoxCloudVelocityPlatform {
            return instance ?: throw IllegalStateException("No implementation of the VoxCloud velocity platform api is loaded.")
        }

        @Internal
        fun register(instance: VoxCloudVelocityPlatform) {
            VoxCloudProxyPlatform.register(instance)
            this.instance = instance
        }

        @Internal
        fun unregister() {
            VoxCloudProxyPlatform.unregister()
            this.instance = null
        }
    }
}
