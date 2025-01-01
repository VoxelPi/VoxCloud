package net.voxelpi.voxcloud.proxy.velocity.api

import net.voxelpi.voxcloud.proxy.api.CloudProxyNode
import net.voxelpi.voxcloud.proxy.velocity.api.player.VelocityPlayerService
import org.jetbrains.annotations.ApiStatus.Internal

interface CloudVelocityProxyNode : CloudProxyNode {

    override val instancePlayerService: VelocityPlayerService

    companion object {
        private var instance: CloudVelocityProxyNode? = null

        /**
         * Returns the current VoxCloud platform instance.
         */
        fun get(): CloudVelocityProxyNode {
            return instance ?: throw IllegalStateException("No implementation of the VoxCloud velocity platform api is loaded.")
        }

        @Internal
        fun register(instance: CloudVelocityProxyNode) {
            CloudProxyNode.register(instance)
            this.instance = instance
        }

        @Internal
        fun unregister() {
            CloudProxyNode.unregister()
            this.instance = null
        }
    }
}
