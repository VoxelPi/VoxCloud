package net.voxelpi.voxcloud.server.api

import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.vault.CloudVault
import net.voxelpi.voxcloud.server.api.link.ServerCloudLink
import net.voxelpi.voxcloud.tether.api.TetherCloudProvider
import org.jetbrains.annotations.ApiStatus

/**
 * Provides access to the server cloud api.
 */
public object ServerCloudProvider {

    /**
     * The [ServerTether] instance of this server.
     */
    public val server: ServerTether
        get() = _server ?: throw IllegalStateException("No implementation of the VoxCloud server tether api is loaded.")

    /**
     * The [CloudVault] of the cloud.
     */
    public val vault: CloudVault
        get() = server.cloudVault

    /**
     * The [CloudCache] of the cloud.
     */
    public val cache: CloudCache
        get() = server.cloudCache

    /**
     * The [ServerCloudLink] of the cloud.
     */
    public val link: ServerCloudLink
        get() = server.cloudLink

    //region Internals
    private var _server: ServerTether? = null

    @ApiStatus.Internal
    public fun register(server: ServerTether) {
        TetherCloudProvider.register(server)
        this._server = server
    }

    @ApiStatus.Internal
    public fun unregister() {
        this._server = null
        TetherCloudProvider.unregister()
    }
    //endregion
}
