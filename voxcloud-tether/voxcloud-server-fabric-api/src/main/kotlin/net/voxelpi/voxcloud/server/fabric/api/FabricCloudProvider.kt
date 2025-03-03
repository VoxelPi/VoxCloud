package net.voxelpi.voxcloud.server.fabric.api

import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.vault.CloudVault
import net.voxelpi.voxcloud.server.api.ServerCloudProvider
import net.voxelpi.voxcloud.server.api.link.ServerCloudLink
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
