package net.voxelpi.voxcloud.server.api

import net.voxelpi.voxcloud.server.api.cloud.player.ServerCloudPlayerService
import net.voxelpi.voxcloud.server.api.player.ServerPlayerService
import net.voxelpi.voxcloud.tether.api.Tether
import org.jetbrains.annotations.ApiStatus

public interface ServerTether : Tether {

    override val instance: TetherServer

    /**
     * The server player service.
     */
    public val serverPlayerService: ServerPlayerService

    /**
     * The server cloud player service.
     */
    public val cloudPlayerService: ServerCloudPlayerService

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
