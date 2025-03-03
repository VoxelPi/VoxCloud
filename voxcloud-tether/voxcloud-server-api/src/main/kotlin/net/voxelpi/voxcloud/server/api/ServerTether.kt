package net.voxelpi.voxcloud.server.api

import net.voxelpi.voxcloud.server.api.instance.ServerInstanceService
import net.voxelpi.voxcloud.server.api.player.ServerCloudPlayerService
import net.voxelpi.voxcloud.tether.api.Tether

public interface ServerTether : Tether {

    override val instance: TetherServer

    /**
     * The server cloud player service.
     */
    public val cloudPlayerService: ServerCloudPlayerService

    /**
     * The server cloud instance service.
     */
    public val cloudInstanceService: ServerInstanceService

    public companion object {

        /**
         * Returns the current VoxCloud platform instance.
         */
        public fun get(): ServerTether {
            return ServerCloudProvider.server
        }
    }
}
