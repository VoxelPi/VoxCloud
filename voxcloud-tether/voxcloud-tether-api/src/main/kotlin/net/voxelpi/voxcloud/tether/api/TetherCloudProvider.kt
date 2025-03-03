package net.voxelpi.voxcloud.tether.api

import net.voxelpi.voxcloud.cloud.api.CloudProvider
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.link.CloudLink
import net.voxelpi.voxcloud.cloud.api.user.CloudUserService
import net.voxelpi.voxcloud.cloud.api.user.profile.MinecraftProfileProvider
import net.voxelpi.voxcloud.cloud.api.user.session.CloudUserSessionService
import net.voxelpi.voxcloud.cloud.api.vault.CloudVault
import org.jetbrains.annotations.ApiStatus

/**
 * Provides access to the tether cloud api.
 */
public object TetherCloudProvider {

    /**
     * The [Tether] instance of this tether.
     */
    public val tether: Tether
        get() = _tether ?: throw IllegalStateException("No implementation of the VoxCloud tether api is loaded.")

    /**
     * The [CloudVault] of the cloud.
     */
    public val vault: CloudVault
        get() = tether.cloudVault

    /**
     * The [CloudCache] of the cloud.
     */
    public val cache: CloudCache
        get() = tether.cloudCache

    /**
     * The [CloudLink] of the cloud.
     */
    public val link: CloudLink
        get() = tether.cloudLink

    /**
     * The minecraft profile provider of the cloud.
     */
    public val minecraftProfileProvider: MinecraftProfileProvider
        get() = tether.minecraftProfileProvider

    /**
     * The user session service of the cloud.
     */
    public val userSessionService: CloudUserSessionService
        get() = tether.cloudUserSessionService

    /**
     * The user service of the cloud.
     */
    public val userService: CloudUserService
        get() = tether.cloudUserService

    //region Internals
    private var _tether: Tether? = null

    @ApiStatus.Internal
    public fun register(tether: Tether) {
        CloudProvider.register(tether)
        this._tether = tether
    }

    @ApiStatus.Internal
    public fun unregister() {
        this._tether = null
        CloudProvider.unregister()
    }
    //endregion
}
