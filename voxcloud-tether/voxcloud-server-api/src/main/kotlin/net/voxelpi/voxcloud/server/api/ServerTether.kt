package net.voxelpi.voxcloud.server.api

import net.voxelpi.voxcloud.server.api.player.ServerTetherPlayerService
import net.voxelpi.voxcloud.tether.api.Tether
import org.jetbrains.annotations.ApiStatus

public interface ServerTether : Tether {

    override val instance: TetherServer

    override val tetherPlayerService: ServerTetherPlayerService

    public companion object {
        private var instance: ServerTether? = null

        /**
         * Returns the current VoxCloud platform instance.
         */
        public fun get(): ServerTether {
            return instance ?: throw IllegalStateException("No implementation of the VoxCloud server tether api is loaded.")
        }

        @ApiStatus.Internal
        public fun register(instance: ServerTether) {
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
