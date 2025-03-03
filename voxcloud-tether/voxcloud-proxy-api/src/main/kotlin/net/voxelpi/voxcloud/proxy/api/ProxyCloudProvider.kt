package net.voxelpi.voxcloud.proxy.api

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
