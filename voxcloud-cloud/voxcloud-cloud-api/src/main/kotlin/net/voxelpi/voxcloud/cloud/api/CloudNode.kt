package net.voxelpi.voxcloud.cloud.api

import net.voxelpi.event.EventScope
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityService
import net.voxelpi.voxcloud.cloud.api.entity.wrapper.CloudEntityWrapper
import net.voxelpi.voxcloud.cloud.api.link.CloudLink
import net.voxelpi.voxcloud.cloud.api.user.CloudUserService
import net.voxelpi.voxcloud.cloud.api.user.profile.MinecraftProfileProvider
import net.voxelpi.voxcloud.cloud.api.user.session.CloudUserSessionService
import net.voxelpi.voxcloud.cloud.api.vault.CloudVault

/**
 * A node that is connected to the cloud.
 */
public interface CloudNode : CloudEntityWrapper {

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
     * The entity service of the cloud.
     */
    public val entityService: CloudEntityService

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

        /**
         * Returns the current VoxCloud node instance.
         */
        public fun get(): CloudNode {
            return CloudBridge.node
        }
    }
}
