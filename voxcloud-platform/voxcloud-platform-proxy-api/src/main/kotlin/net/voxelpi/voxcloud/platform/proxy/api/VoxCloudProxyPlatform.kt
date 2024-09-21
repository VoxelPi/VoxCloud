package net.voxelpi.voxcloud.platform.proxy.api

import net.voxelpi.voxcloud.network.api.service.proxy.NetworkProxy
import net.voxelpi.voxcloud.platform.api.VoxCloudPlatform
import net.voxelpi.voxcloud.platform.proxy.api.player.ProxyPlayerService
import org.jetbrains.annotations.ApiStatus.Internal

interface VoxCloudProxyPlatform : VoxCloudPlatform {

    override val service: NetworkProxy

    override val platformPlayerService: ProxyPlayerService

    companion object {
        private var instance: VoxCloudProxyPlatform? = null

        /**
         * Returns the current VoxCloud platform instance.
         */
        fun get(): VoxCloudProxyPlatform {
            return instance ?: throw IllegalStateException("No implementation of the VoxCloud proxy platform api is loaded.")
        }

        @Internal
        fun register(instance: VoxCloudProxyPlatform) {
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
