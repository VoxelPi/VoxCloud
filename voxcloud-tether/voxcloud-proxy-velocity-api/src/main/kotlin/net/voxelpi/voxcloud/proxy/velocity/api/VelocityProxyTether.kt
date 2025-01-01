package net.voxelpi.voxcloud.proxy.velocity.api

import net.voxelpi.voxcloud.proxy.api.ProxyTether
import net.voxelpi.voxcloud.proxy.velocity.api.player.VelocityPlayerService
import net.voxelpi.voxcloud.proxy.velocity.api.server.VelocityProxyServerRegistry
import org.jetbrains.annotations.ApiStatus.Internal

interface VelocityProxyTether : ProxyTether {

    override val instancePlayerService: VelocityPlayerService

    override val serverRegistry: VelocityProxyServerRegistry

    companion object {
        private var instance: VelocityProxyTether? = null

        /**
         * Returns the current VoxCloud platform instance.
         */
        fun get(): VelocityProxyTether {
            return instance ?: throw IllegalStateException("No implementation of the VoxCloud velocity platform api is loaded.")
        }

        @Internal
        fun register(instance: VelocityProxyTether) {
            ProxyTether.register(instance)
            this.instance = instance
        }

        @Internal
        fun unregister() {
            ProxyTether.unregister()
            this.instance = null
        }
    }
}
