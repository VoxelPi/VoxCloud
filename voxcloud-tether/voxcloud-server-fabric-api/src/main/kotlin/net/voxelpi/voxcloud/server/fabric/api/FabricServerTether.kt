package net.voxelpi.voxcloud.server.fabric.api

import net.voxelpi.voxcloud.server.api.ServerTether
import net.voxelpi.voxcloud.server.fabric.api.player.FabricServerCloudPlayerService
import org.jetbrains.annotations.ApiStatus

public interface FabricServerTether : ServerTether {

    override val cloudPlayerService: FabricServerCloudPlayerService

    public companion object {
        private var instance: FabricServerTether? = null

        /**
         * Returns the current VoxCloud platform instance.
         */
        public fun get(): FabricServerTether {
            return instance ?: throw IllegalStateException("No implementation of the VoxCloud fabric tether api is loaded.")
        }

        @ApiStatus.Internal
        public fun register(instance: FabricServerTether) {
            ServerTether.register(instance)
            this.instance = instance
        }

        @ApiStatus.Internal
        public fun unregister() {
            this.instance = null
            ServerTether.unregister()
        }
    }
}
