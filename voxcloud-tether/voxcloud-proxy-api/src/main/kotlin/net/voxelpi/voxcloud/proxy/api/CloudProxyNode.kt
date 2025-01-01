package net.voxelpi.voxcloud.proxy.api

import net.voxelpi.voxcloud.cloud.api.instance.proxy.CloudProxy
import net.voxelpi.voxcloud.proxy.api.player.ProxyPlayerService
import net.voxelpi.voxcloud.tether.api.CloudInstanceNode
import org.jetbrains.annotations.ApiStatus.Internal

interface CloudProxyNode : CloudInstanceNode {

    override val instance: CloudProxy

    override val instancePlayerService: ProxyPlayerService

    companion object {
        private var instance: CloudProxyNode? = null

        /**
         * Returns the current VoxCloud platform instance.
         */
        fun get(): CloudProxyNode {
            return instance ?: throw IllegalStateException("No implementation of the VoxCloud proxy platform api is loaded.")
        }

        @Internal
        fun register(instance: CloudProxyNode) {
            CloudInstanceNode.register(instance)
            this.instance = instance
        }

        @Internal
        fun unregister() {
            CloudInstanceNode.unregister()
            this.instance = null
        }
    }
}
