package net.voxelpi.voxcloud.tether.api

import net.voxelpi.event.EventScope
import net.voxelpi.voxcloud.cloud.api.CloudContext
import net.voxelpi.voxcloud.cloud.api.NodeCloudBridge
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.link.CloudLink
import net.voxelpi.voxcloud.cloud.api.vault.CloudVault
import org.jetbrains.annotations.ApiStatus

/**
 * Provides access to the tether cloud api.
 */
public object TetherCloudBridge : TetherAccess {

    /**
     * The [Tether] instance of this tether.
     */
    public val node: Tether
        get() = _node ?: throw IllegalStateException("No implementation of the VoxCloud tether api is loaded.")

    override val cloud: CloudContext
        get() = node.cloud

    override val instance: InstanceContext
        get() = node.instance

    override val eventScope: EventScope
        get() = node.eventScope

    override val vault: CloudVault
        get() = node.vault

    override val cache: CloudCache
        get() = node.cache

    override val link: CloudLink
        get() = node.link

    //region Internals
    private var _node: Tether? = null

    @ApiStatus.Internal
    public fun register(tether: Tether) {
        NodeCloudBridge.register(tether)
        this._node = tether
    }

    @ApiStatus.Internal
    public fun unregister() {
        this._node = null
        NodeCloudBridge.unregister()
    }
    //endregion
}
