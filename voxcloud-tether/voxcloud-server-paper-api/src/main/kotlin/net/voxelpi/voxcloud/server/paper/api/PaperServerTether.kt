package net.voxelpi.voxcloud.server.paper.api

import net.voxelpi.voxcloud.server.api.ServerTether
import net.voxelpi.voxcloud.server.paper.api.player.PaperServerCloudPlayerService
import org.jetbrains.annotations.ApiStatus

public interface PaperServerTether : ServerTether {

    override val cloudPlayerService: PaperServerCloudPlayerService

    public companion object {
        private var instance: PaperServerTether? = null

        /**
         * Returns the current VoxCloud platform instance.
         */
        public fun get(): PaperServerTether {
            return instance ?: throw IllegalStateException("No implementation of the VoxCloud paper tether api is loaded.")
        }

        @ApiStatus.Internal
        public fun register(instance: PaperServerTether) {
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
