package net.voxelpi.voxcloud.proxy.api

import net.voxelpi.voxcloud.proxy.api.instance.ProxyInstanceService
import net.voxelpi.voxcloud.proxy.api.instance.server.ProxyServerAdapterService
import net.voxelpi.voxcloud.proxy.api.player.ProxyCloudPlayerService
import net.voxelpi.voxcloud.tether.api.Tether
import org.jetbrains.annotations.ApiStatus

public interface ProxyTether : Tether {

    override val instance: TetherProxy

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
        private var instance: ProxyTether? = null

        /**
         * Returns the current VoxCloud platform instance.
         */
        public fun get(): ProxyTether {
            return instance ?: throw IllegalStateException("No implementation of the VoxCloud proxy tether api is loaded.")
        }

        @ApiStatus.Internal
        public fun register(instance: ProxyTether) {
            Tether.register(instance)
            this.instance = instance
        }

        @ApiStatus.Internal
        public fun unregister() {
            this.instance = null
            Tether.unregister()
        }
    }
}
