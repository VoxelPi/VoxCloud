package net.voxelpi.voxcloud.proxy.api

import net.voxelpi.event.EventScope
import net.voxelpi.voxcloud.cloud.api.CloudContext
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.vault.CloudVault
import net.voxelpi.voxcloud.proxy.api.link.ProxyCloudLink
import net.voxelpi.voxcloud.tether.api.TetherCloudBridge
import org.jetbrains.annotations.ApiStatus

/**
 * Provides access to the proxy cloud api.
 */
public object ProxyCloudBridge : ProxyTetherAccess {

    /**
     * The [ProxyTether] instance of this tether.
     */
    public val node: ProxyTether
        get() = _proxy ?: throw IllegalStateException("No implementation of the VoxCloud proxy tether api is loaded.")

    override val cloud: CloudContext
        get() = node.cloud

    override val proxy: ProxyContext
        get() = node.proxy

    override val eventScope: EventScope
        get() = node.eventScope

    override val vault: CloudVault
        get() = node.vault

    override val cache: CloudCache
        get() = node.cache

    override val link: ProxyCloudLink
        get() = node.link

    //region Internals
    private var _proxy: ProxyTether? = null

    @ApiStatus.Internal
    public fun register(proxy: ProxyTether) {
        TetherCloudBridge.register(proxy)
        this._proxy = proxy
    }

    @ApiStatus.Internal
    public fun unregister() {
        this._proxy = null
        TetherCloudBridge.unregister()
    }
    //endregion
}
