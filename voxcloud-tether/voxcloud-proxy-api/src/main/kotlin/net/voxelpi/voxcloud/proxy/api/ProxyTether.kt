package net.voxelpi.voxcloud.proxy.api

import net.voxelpi.voxcloud.proxy.api.instance.ProxyInstanceService
import net.voxelpi.voxcloud.proxy.api.instance.server.ProxyServerAdapterService
import net.voxelpi.voxcloud.proxy.api.link.ProxyCloudLink
import net.voxelpi.voxcloud.proxy.api.player.ProxyCloudPlayerService
import net.voxelpi.voxcloud.tether.api.Tether

public interface ProxyTether : Tether {

    override val instance: TetherProxy

    override val cloudLink: ProxyCloudLink

    /**
     * The proxy player service.
     */
    public val cloudPlayerService: ProxyCloudPlayerService

    /**
     * Manages all cloud instances on the proxy.
     */
    public val instanceService: ProxyInstanceService

    /**
     * Manages server registrations in the proxy.
     */
    public val serverAdapterService: ProxyServerAdapterService

    public companion object {

        /**
         * Returns the current VoxCloud platform instance.
         */
        public fun get(): ProxyTether {
            return ProxyCloudProvider.proxy
        }
    }
}
