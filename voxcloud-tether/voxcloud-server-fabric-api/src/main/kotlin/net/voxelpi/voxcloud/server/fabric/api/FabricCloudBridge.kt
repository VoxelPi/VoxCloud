package net.voxelpi.voxcloud.server.fabric.api

import net.voxelpi.event.EventScope
import net.voxelpi.voxcloud.cloud.api.CloudContext
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.vault.CloudVault
import net.voxelpi.voxcloud.server.api.ServerCloudBridge
import net.voxelpi.voxcloud.server.api.link.ServerCloudLink
import org.jetbrains.annotations.ApiStatus

/**
 * Provides access to the fabric server cloud api.
 */
public object FabricCloudBridge : FabricServerTetherAccess {

    /**
     * The [FabricServerTether] instance of this tether.
     */
    public val node: FabricServerTether
        get() = _node ?: throw IllegalStateException("No implementation of the VoxCloud fabric server tether api is loaded.")

    override val eventScope: EventScope
        get() = node.eventScope

    override val server: FabricServerContext
        get() = node.server

    override val cloud: CloudContext
        get() = node.cloud

    override val vault: CloudVault
        get() = node.vault

    override val cache: CloudCache
        get() = node.cache

    override val link: ServerCloudLink
        get() = node.link

    //region Internals
    private var _node: FabricServerTether? = null

    @ApiStatus.Internal
    public fun register(server: FabricServerTether) {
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
