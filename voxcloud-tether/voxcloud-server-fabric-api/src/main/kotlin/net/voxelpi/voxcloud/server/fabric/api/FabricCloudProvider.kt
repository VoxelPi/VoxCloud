package net.voxelpi.voxcloud.server.fabric.api

import net.voxelpi.voxcloud.server.api.ServerCloudProvider
import org.jetbrains.annotations.ApiStatus

/**
 * Provides access to the fabric server cloud api.
 */
public object FabricCloudProvider {

    /**
     * The [FabricServerTether] instance of this server.
     */
    public val server: FabricServerTether
        get() = _server ?: throw IllegalStateException("No implementation of the VoxCloud fabric server tether api is loaded.")

    //region Internals
    private var _server: FabricServerTether? = null

    @ApiStatus.Internal
    public fun register(server: FabricServerTether) {
        ServerCloudProvider.register(server)
        this._server = server
    }

    @ApiStatus.Internal
    public fun unregister() {
        this._server = null
        ServerCloudProvider.unregister()
    }
    //endregion
}
