package net.voxelpi.voxcloud.proxy.velocity.api

import net.voxelpi.voxcloud.proxy.api.ProxyCloudProvider
import org.jetbrains.annotations.ApiStatus

/**
 * Provides access to the velocity proxy cloud api.
 */
public object VelocityCloudProvider {

    /**
     * The [VelocityProxyTether] instance of this proxy.
     */
    public val proxy: VelocityProxyTether
        get() = _proxy ?: throw IllegalStateException("No implementation of the VoxCloud velocity proxy tether api is loaded.")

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
