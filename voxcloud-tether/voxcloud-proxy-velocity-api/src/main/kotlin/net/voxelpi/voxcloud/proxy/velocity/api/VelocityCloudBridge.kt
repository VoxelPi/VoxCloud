package net.voxelpi.voxcloud.proxy.velocity.api

import net.voxelpi.event.EventScope
import net.voxelpi.voxcloud.cloud.api.CloudContext
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.vault.CloudVault
import net.voxelpi.voxcloud.proxy.api.ProxyCloudBridge
import net.voxelpi.voxcloud.proxy.api.link.ProxyCloudLink
import org.jetbrains.annotations.ApiStatus

/**
 * Provides access to the velocity proxy cloud api.
 */
public object VelocityCloudBridge : VelocityProxyTetherAccess {

    /**
     * The [VelocityProxyTether] instance of this tether.
     */
    public val node: VelocityProxyTether
        get() = _node ?: throw IllegalStateException("No implementation of the VoxCloud velocity proxy tether api is loaded.")

    override val cloud: CloudContext
        get() = node.cloud

    override val proxy: VelocityProxyContext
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
    private var _node: VelocityProxyTether? = null

    @ApiStatus.Internal
    public fun register(proxy: VelocityProxyTether) {
        ProxyCloudBridge.register(proxy)
        this._node = proxy
    }

    @ApiStatus.Internal
    public fun unregister() {
        this._node = null
        ProxyCloudBridge.unregister()
    }
    //endregion
}
