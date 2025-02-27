package net.voxelpi.voxcloud.cloud.api

import net.voxelpi.event.EventScope
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.link.CloudLink
import net.voxelpi.voxcloud.cloud.api.user.CloudUserService
import net.voxelpi.voxcloud.cloud.api.user.profile.MinecraftProfileProvider
import net.voxelpi.voxcloud.cloud.api.user.session.CloudUserSessionService
import net.voxelpi.voxcloud.cloud.api.vault.CloudVault
import org.jetbrains.annotations.ApiStatus

/**
 * A node that is connected to the cloud.
 */
public interface CloudNode {

    /**
     * The cloud id of the node.
     */
    public val id: CloudId

    /**
     * The name of the node.
     */
    public val name: String
        get() = id.name

    /**
     * The link of the cloud.
     */
    public val cloudLink: CloudLink

    /**
     * The vault of the cloud.
     */
    public val cloudVault: CloudVault

    /**
     * The cache of the cloud.
     */
    public val cloudCache: CloudCache

    /**
     * The event scope of the cloud node.
     */
    public val eventScope: EventScope

    /**
     * The minecraft profile provider.
     */
    public val minecraftProfileProvider: MinecraftProfileProvider

    /**
     * The cloud user session provider.
     */
    public val cloudUserSessionService: CloudUserSessionService

    /**
     * The cloud user service.
     */
    public val cloudUserService: CloudUserService

    public companion object {
        private var instance: CloudNode? = null

        /**
         * Returns the current VoxCloud node instance.
         */
        public fun get(): CloudNode {
            return instance ?: throw IllegalStateException("No implementation of the VoxCloud node API is loaded")
        }

        @ApiStatus.Internal
        public fun register(instance: CloudNode) {
            this.instance = instance
        }

        @ApiStatus.Internal
        public fun unregister() {
            this.instance = null
        }
    }
}
