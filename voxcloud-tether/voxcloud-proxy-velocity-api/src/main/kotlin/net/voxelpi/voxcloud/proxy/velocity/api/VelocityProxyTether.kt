package net.voxelpi.voxcloud.proxy.velocity.api

import net.voxelpi.voxcloud.proxy.api.ProxyTether
import net.voxelpi.voxcloud.proxy.velocity.api.player.VelocityCloudPlayerService
import net.voxelpi.voxcloud.proxy.velocity.api.server.VelocityServerAdapterService

public interface VelocityProxyTether : ProxyTether {

    override val cloudPlayerService: VelocityCloudPlayerService

    override val serverAdapterService: VelocityServerAdapterService

    public companion object {

        /**
         * Returns the current VoxCloud platform instance.
         */
        public fun get(): VelocityProxyTether {
            return VelocityCloudProvider.proxy
        }
    }
}
