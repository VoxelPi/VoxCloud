package net.voxelpi.voxcloud.server.fabric.api

import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.user.CloudUserService
import net.voxelpi.voxcloud.cloud.api.user.profile.MinecraftProfileProvider
import net.voxelpi.voxcloud.cloud.api.user.session.CloudUserSessionService
import net.voxelpi.voxcloud.cloud.api.vault.CloudVault
import net.voxelpi.voxcloud.server.api.ServerCloudProvider
import net.voxelpi.voxcloud.server.api.link.ServerCloudLink
import net.voxelpi.voxcloud.server.fabric.api.player.FabricServerCloudPlayerService
import org.jetbrains.annotations.ApiStatus

/**
 * Provides access to the fabric server cloud api.
 */
public object FabricCloudBridge {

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

    /**
     * The minecraft profile provider of the cloud.
     */
    public val minecraftProfileProvider: MinecraftProfileProvider
        get() = server.minecraftProfileProvider

    /**
     * The user session service of the cloud.
     */
    public val userSessionService: CloudUserSessionService
        get() = server.cloudUserSessionService

    /**
     * The user service of the cloud.
     */
    public val userService: CloudUserService
        get() = server.cloudUserService

    /**
     * The player service of the cloud.
     */
    public val playerService: FabricServerCloudPlayerService
        get() = server.cloudPlayerService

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
