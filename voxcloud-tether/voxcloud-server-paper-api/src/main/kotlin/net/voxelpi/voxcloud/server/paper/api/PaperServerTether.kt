package net.voxelpi.voxcloud.server.paper.api

import net.voxelpi.voxcloud.server.api.ServerTether
import net.voxelpi.voxcloud.server.paper.api.player.PaperServerCloudPlayerService

public interface PaperServerTether : ServerTether {

    override val cloudPlayerService: PaperServerCloudPlayerService

    public companion object {

        /**
         * Returns the current VoxCloud platform instance.
         */
        public fun get(): PaperServerTether {
            return PaperCloudProvider.server
        }
    }
}
