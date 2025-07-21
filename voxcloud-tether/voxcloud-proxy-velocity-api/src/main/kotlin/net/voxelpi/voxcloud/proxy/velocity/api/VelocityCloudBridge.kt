package net.voxelpi.voxcloud.proxy.velocity.api

import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.user.CloudUserService
import net.voxelpi.voxcloud.cloud.api.user.profile.MinecraftProfileProvider
import net.voxelpi.voxcloud.cloud.api.user.session.CloudUserSessionService
import net.voxelpi.voxcloud.cloud.api.vault.CloudVault
import net.voxelpi.voxcloud.proxy.api.ProxyCloudProvider
import net.voxelpi.voxcloud.proxy.api.link.ProxyCloudLink
import net.voxelpi.voxcloud.proxy.velocity.api.player.VelocityCloudPlayerService
import org.jetbrains.annotations.ApiStatus

/**
 * Provides access to the velocity proxy cloud api.
 */
public object VelocityCloudBridge {

    /**
     * The [VelocityProxyTether] instance of this proxy.
     */
    public val proxy: VelocityProxyTether
        get() = _proxy ?: throw IllegalStateException("No implementation of the VoxCloud velocity proxy tether api is loaded.")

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

    /**
     * The player service of the cloud.
     */
    public val playerService: VelocityCloudPlayerService
        get() = proxy.cloudPlayerService

    //region Internals
    private var _proxy: VelocityProxyTether? = null

    @ApiStatus.Internal
    public fun register(proxy: VelocityProxyTether) {
        ProxyCloudProvider.register(proxy)
        this._proxy = proxy
    }

    @ApiStatus.Internal
    public fun unregister() {
        this._proxy = null
        ProxyCloudProvider.unregister()
    }
    //endregion
}
