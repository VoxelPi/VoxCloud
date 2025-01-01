package net.voxelpi.voxcloud.proxy.api

import net.voxelpi.voxcloud.cloud.api.instance.proxy.CloudProxy
import net.voxelpi.voxcloud.proxy.api.player.ProxyPlayerService
import net.voxelpi.voxcloud.proxy.api.server.ProxyServerRegistry
import net.voxelpi.voxcloud.tether.api.Tether
import org.jetbrains.annotations.ApiStatus

public interface ProxyTether : Tether {

    override val instance: CloudProxy

    override val instancePlayerService: ProxyPlayerService

    public val serverRegistry: ProxyServerRegistry

    public companion object {
        private var instance: ProxyTether? = null

        /**
         * Returns the current VoxCloud platform instance.
         */
        public fun get(): ProxyTether {
            return instance ?: throw IllegalStateException("No implementation of the VoxCloud proxy platform api is loaded.")
        }

        @ApiStatus.Internal
        public fun register(instance: ProxyTether) {
            Tether.register(instance)
            this.instance = instance
        }

        @ApiStatus.Internal
        public fun unregister() {
            Tether.unregister()
            this.instance = null
        }
    }
}
