package net.voxelpi.voxcloud.server.paper.api

import net.voxelpi.event.EventScope
import net.voxelpi.voxcloud.cloud.api.CloudContext
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.vault.CloudVault
import net.voxelpi.voxcloud.server.api.ServerCloudBridge
import net.voxelpi.voxcloud.server.api.link.ServerCloudLink
import org.jetbrains.annotations.ApiStatus

/**
 * Provides access to the paper server cloud api.
 */
public object PaperCloudBridge : PaperServerTetherAccess {

    public val node: PaperServerTether
        get() = _node ?: throw IllegalStateException("No implementation of the VoxCloud paper server tether api is loaded.")

    override val cloud: CloudContext
        get() = node.cloud

    override val server: PaperServerContext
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
    private var _node: PaperServerTether? = null

    @ApiStatus.Internal
    public fun register(server: PaperServerTether) {
        ServerCloudBridge.register(server)
        this._node = server
    }

    @ApiStatus.Internal
    public fun unregister() {
        this._node = null
        ServerCloudBridge.unregister()
    }
    //endregion
}
