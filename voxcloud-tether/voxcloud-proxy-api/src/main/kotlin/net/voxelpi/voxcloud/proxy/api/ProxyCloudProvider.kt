package net.voxelpi.voxcloud.proxy.api

import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.user.CloudUserService
import net.voxelpi.voxcloud.cloud.api.user.profile.MinecraftProfileProvider
import net.voxelpi.voxcloud.cloud.api.user.session.CloudUserSessionService
import net.voxelpi.voxcloud.cloud.api.vault.CloudVault
import net.voxelpi.voxcloud.proxy.api.link.ProxyCloudLink
import net.voxelpi.voxcloud.tether.api.TetherCloudProvider
import org.jetbrains.annotations.ApiStatus

/**
 * Provides access to the proxy cloud api.
 */
public object ProxyCloudProvider {

    /**
     * The [ProxyTether] instance of this proxy.
     */
    public val proxy: ProxyTether
        get() = _proxy ?: throw IllegalStateException("No implementation of the VoxCloud proxy tether api is loaded.")

    /**
     * The [CloudVault] of the cloud.
     */
    public val vault: CloudVault
        get() = proxy.cloudVault

    /**
     * The [CloudCache] of the cloud.
     */
    public val cache: CloudCache
        get() = proxy.cloudCache

    /**
     * The [ProxyCloudLink] of the cloud.
     */
    public val link: ProxyCloudLink
        get() = proxy.cloudLink

    /**
     * The minecraft profile provider of the cloud.
     */
    public val minecraftProfileProvider: MinecraftProfileProvider
        get() = proxy.minecraftProfileProvider

    /**
     * The user session service of the cloud.
     */
    public val userSessionService: CloudUserSessionService
        get() = proxy.cloudUserSessionService

    /**
     * The user service of the cloud.
     */
    public val userService: CloudUserService
        get() = proxy.cloudUserService

    //region Internals
    private var _proxy: ProxyTether? = null

    @ApiStatus.Internal
    public fun register(proxy: ProxyTether) {
        TetherCloudProvider.register(proxy)
        this._proxy = proxy
    }

    @ApiStatus.Internal
    public fun unregister() {
        this._proxy = null
        TetherCloudProvider.unregister()
    }
    //endregion
}
