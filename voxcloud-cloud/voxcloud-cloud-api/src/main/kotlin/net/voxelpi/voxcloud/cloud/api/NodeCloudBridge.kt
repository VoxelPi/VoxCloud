package net.voxelpi.voxcloud.cloud.api

import net.voxelpi.event.EventScope
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.link.CloudLink
import net.voxelpi.voxcloud.cloud.api.vault.CloudVault
import org.jetbrains.annotations.ApiStatus

/**
 * Provides access to the cloud api.
 */
public object NodeCloudBridge : NodeAccess {

    /**
     * This [Node].
     */
    public val node: Node
        get() = _node ?: throw IllegalStateException("No implementation of the VoxCloud node API is loaded")

    override val cloud: CloudContext
        get() = node.cloud

    override val eventScope: EventScope
        get() = node.eventScope

    override val vault: CloudVault
        get() = node.vault

    override val cache: CloudCache
        get() = node.cache

    override val link: CloudLink
        get() = node.link

    //region Internals
    private var _node: Node? = null

    @ApiStatus.Internal
    public fun register(node: Node) {
        this._node = node
    }

    @ApiStatus.Internal
    public fun unregister() {
        this._node = null
    }
    //endregion
}
