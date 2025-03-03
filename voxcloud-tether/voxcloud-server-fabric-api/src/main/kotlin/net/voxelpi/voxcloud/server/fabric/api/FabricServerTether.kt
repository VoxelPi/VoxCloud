package net.voxelpi.voxcloud.server.fabric.api

import net.voxelpi.voxcloud.server.api.ServerTether
import net.voxelpi.voxcloud.server.fabric.api.player.FabricServerCloudPlayerService

public interface FabricServerTether : ServerTether {

    override val cloudPlayerService: FabricServerCloudPlayerService

    public companion object {

        /**
         * Returns the current VoxCloud platform instance.
         */
        public fun get(): FabricServerTether {
            return FabricCloudProvider.server
        }
    }
}
