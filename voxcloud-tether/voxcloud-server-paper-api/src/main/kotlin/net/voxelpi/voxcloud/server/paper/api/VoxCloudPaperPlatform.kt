package net.voxelpi.voxcloud.server.paper.api

import net.voxelpi.voxcloud.server.api.VoxCloudServerPlatform
import net.voxelpi.voxcloud.server.paper.api.player.PaperPlayerService
import org.jetbrains.annotations.ApiStatus.Internal

interface VoxCloudPaperPlatform : VoxCloudServerPlatform {

    override val instancePlayerService: PaperPlayerService

    companion object {
        private var instance: VoxCloudPaperPlatform? = null

        /**
         * Returns the current VoxCloud platform instance.
         */
        fun get(): VoxCloudPaperPlatform {
            return instance ?: throw IllegalStateException("No implementation of the VoxCloud paper platform api is loaded.")
        }

        @Internal
        fun register(instance: VoxCloudPaperPlatform) {
            VoxCloudServerPlatform.register(instance)
            this.instance = instance
        }

        @Internal
        fun unregister() {
            VoxCloudServerPlatform.unregister()
            this.instance = null
        }
    }
}
