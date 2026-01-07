package net.voxelpi.voxcloud.server.api

import net.voxelpi.event.EventScope
import net.voxelpi.voxcloud.cloud.api.CloudContext
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.vault.CloudVault
import net.voxelpi.voxcloud.server.api.link.ServerCloudLink
import net.voxelpi.voxcloud.tether.api.TetherCloudBridge
import org.jetbrains.annotations.ApiStatus

/**
 * Provides access to the server cloud api.
 */
public object ServerCloudBridge : ServerTetherAccess {

    public val node: ServerTether
        get() = _node ?: throw IllegalStateException("No implementation of the VoxCloud server tether api is loaded.")

    override val cloud: CloudContext
        get() = node.cloud

    override val server: ServerContext
        get() = node.server

    override val eventScope: EventScope
        get() = node.eventScope

    override val vault: CloudVault
        get() = node.vault

    override val cache: CloudCache
        get() = node.cache

    override val link: ServerCloudLink
        get() = node.link

    //region Internals
    private var _node: ServerTether? = null

    @ApiStatus.Internal
    public fun register(server: ServerTether) {
        TetherCloudBridge.register(server)
        this._node = server
    }

    @ApiStatus.Internal
    public fun unregister() {
        this._node = null
        TetherCloudBridge.unregister()
    }
    //endregion
}
