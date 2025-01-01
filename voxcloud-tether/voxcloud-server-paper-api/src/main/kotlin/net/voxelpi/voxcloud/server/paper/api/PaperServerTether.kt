package net.voxelpi.voxcloud.server.paper.api

import net.voxelpi.voxcloud.server.api.ServerTether
import net.voxelpi.voxcloud.server.paper.api.player.PaperPlayerService
import org.jetbrains.annotations.ApiStatus.Internal

interface PaperServerTether : ServerTether {

    override val instancePlayerService: PaperPlayerService

    companion object {
        private var instance: PaperServerTether? = null

        /**
         * Returns the current VoxCloud platform instance.
         */
        fun get(): PaperServerTether {
            return instance ?: throw IllegalStateException("No implementation of the VoxCloud paper platform api is loaded.")
        }

        @Internal
        fun register(instance: PaperServerTether) {
            ServerTether.register(instance)
            this.instance = instance
        }

        @Internal
        fun unregister() {
            ServerTether.unregister()
            this.instance = null
        }
    }
}
