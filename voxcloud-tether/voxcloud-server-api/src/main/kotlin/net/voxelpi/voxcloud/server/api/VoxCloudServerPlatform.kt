package net.voxelpi.voxcloud.server.api

import net.voxelpi.voxcloud.cloud.api.instance.server.CloudServer
import net.voxelpi.voxcloud.server.api.player.ServerPlayerService
import net.voxelpi.voxcloud.tether.api.CloudInstanceNode
import org.jetbrains.annotations.ApiStatus.Internal

interface VoxCloudServerPlatform : CloudInstanceNode {

    override val instance: CloudServer

    override val instancePlayerService: ServerPlayerService

    companion object {
        private var instance: VoxCloudServerPlatform? = null

        /**
         * Returns the current VoxCloud platform instance.
         */
        fun get(): VoxCloudServerPlatform {
            return instance ?: throw IllegalStateException("No implementation of the VoxCloud server platform api is loaded.")
        }

        @Internal
        fun register(instance: VoxCloudServerPlatform) {
            CloudInstanceNode.register(instance)
            this.instance = instance
        }

        @Internal
        fun unregister() {
            CloudInstanceNode.unregister()
            this.instance = null
        }
    }
}
