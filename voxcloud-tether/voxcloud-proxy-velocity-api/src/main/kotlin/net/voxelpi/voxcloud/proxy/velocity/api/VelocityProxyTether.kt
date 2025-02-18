package net.voxelpi.voxcloud.proxy.velocity.api

import net.voxelpi.voxcloud.proxy.api.ProxyTether
import net.voxelpi.voxcloud.proxy.velocity.api.player.VelocityTetherPlayerService
import net.voxelpi.voxcloud.proxy.velocity.api.server.VelocityServerAdapterService
import org.jetbrains.annotations.ApiStatus

public interface VelocityProxyTether : ProxyTether {

    override val tetherPlayerService: VelocityTetherPlayerService

    override val serverAdapterService: VelocityServerAdapterService

    public companion object {
        private var instance: VelocityProxyTether? = null

        /**
         * Returns the current VoxCloud platform instance.
         */
        public fun get(): VelocityProxyTether {
            return instance ?: throw IllegalStateException("No implementation of the VoxCloud velocity tether api is loaded.")
        }

        @ApiStatus.Internal
        public fun register(instance: VelocityProxyTether) {
            ProxyTether.register(instance)
            this.instance = instance
        }

        @ApiStatus.Internal
        public fun unregister() {
            this.instance = null
            ProxyTether.unregister()
        }
    }
}
