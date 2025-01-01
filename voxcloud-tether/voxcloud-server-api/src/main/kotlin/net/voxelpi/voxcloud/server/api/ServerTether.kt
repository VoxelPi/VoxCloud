package net.voxelpi.voxcloud.server.api

import net.voxelpi.voxcloud.cloud.api.instance.server.CloudServer
import net.voxelpi.voxcloud.server.api.player.ServerPlayerService
import net.voxelpi.voxcloud.tether.api.Tether
import org.jetbrains.annotations.ApiStatus.Internal

interface ServerTether : Tether {

    override val instance: CloudServer

    override val instancePlayerService: ServerPlayerService

    companion object {
        private var instance: ServerTether? = null

        /**
         * Returns the current VoxCloud platform instance.
         */
        fun get(): ServerTether {
            return instance ?: throw IllegalStateException("No implementation of the VoxCloud server platform api is loaded.")
        }

        @Internal
        fun register(instance: ServerTether) {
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
