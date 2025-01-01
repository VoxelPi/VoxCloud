package net.voxelpi.voxcloud.proxy.api

import net.voxelpi.voxcloud.cloud.api.instance.proxy.CloudProxy
import net.voxelpi.voxcloud.proxy.api.player.ProxyPlayerService
import net.voxelpi.voxcloud.proxy.api.server.ProxyServerRegistry
import net.voxelpi.voxcloud.tether.api.Tether
import org.jetbrains.annotations.ApiStatus.Internal

interface ProxyTether : Tether {

    override val instance: CloudProxy

    override val instancePlayerService: ProxyPlayerService

    val serverRegistry: ProxyServerRegistry

    companion object {
        private var instance: ProxyTether? = null

        /**
         * Returns the current VoxCloud platform instance.
         */
        fun get(): ProxyTether {
            return instance ?: throw IllegalStateException("No implementation of the VoxCloud proxy platform api is loaded.")
        }

        @Internal
        fun register(instance: ProxyTether) {
            Tether.register(instance)
            this.instance = instance
        }

        @Internal
        fun unregister() {
            Tether.unregister()
            this.instance = null
        }
    }
}
