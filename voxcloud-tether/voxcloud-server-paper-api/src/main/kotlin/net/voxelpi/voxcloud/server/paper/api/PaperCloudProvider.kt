package net.voxelpi.voxcloud.server.paper.api

import net.voxelpi.voxcloud.server.api.ServerCloudProvider
import org.jetbrains.annotations.ApiStatus

/**
 * Provides access to the paper server cloud api.
 */
public object PaperCloudProvider {

    /**
     * The [PaperServerTether] instance of this server.
     */
    public val server: PaperServerTether
        get() = _server ?: throw IllegalStateException("No implementation of the VoxCloud paper server tether api is loaded.")

    //region Internals
    private var _server: PaperServerTether? = null

    @ApiStatus.Internal
    public fun register(server: PaperServerTether) {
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
