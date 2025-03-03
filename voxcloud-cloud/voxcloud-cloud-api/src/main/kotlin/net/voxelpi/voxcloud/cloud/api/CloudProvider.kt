package net.voxelpi.voxcloud.cloud.api

import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.link.CloudLink
import net.voxelpi.voxcloud.cloud.api.user.CloudUserService
import net.voxelpi.voxcloud.cloud.api.user.profile.MinecraftProfileProvider
import net.voxelpi.voxcloud.cloud.api.user.session.CloudUserSessionService
import net.voxelpi.voxcloud.cloud.api.vault.CloudVault
import org.jetbrains.annotations.ApiStatus

/**
 * Provides access to the cloud api.
 */
public object CloudProvider {

    /**
     * The [CloudNode] instance of this node.
     */
    public val node: CloudNode
        get() = _node ?: throw IllegalStateException("No implementation of the VoxCloud node API is loaded")

    /**
     * The [CloudVault] of the cloud.
     */
    public val vault: CloudVault
        get() = node.cloudVault

    /**
     * The [CloudCache] of the cloud.
     */
    public val cache: CloudCache
        get() = node.cloudCache

    /**
     * The [CloudLink] of the cloud.
     */
    public val link: CloudLink
        get() = node.cloudLink

    /**
     * The minecraft profile provider of the cloud.
     */
    public val minecraftProfileProvider: MinecraftProfileProvider
        get() = node.minecraftProfileProvider

    /**
     * The user session service of the cloud.
     */
    public val userSessionService: CloudUserSessionService
        get() = node.cloudUserSessionService

    /**
     * The user service of the cloud.
     */
    public val userService: CloudUserService
        get() = node.cloudUserService

    //region Internals
    private var _node: CloudNode? = null

    @ApiStatus.Internal
    public fun register(node: CloudNode) {
        this._node = node
    }

    @ApiStatus.Internal
    public fun unregister() {
        this._node = null
    }
    //endregion
}
