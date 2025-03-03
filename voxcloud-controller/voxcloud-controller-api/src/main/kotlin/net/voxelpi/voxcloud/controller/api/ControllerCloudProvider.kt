package net.voxelpi.voxcloud.controller.api

import net.voxelpi.voxcloud.cloud.api.CloudProvider
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.user.CloudUserService
import net.voxelpi.voxcloud.cloud.api.user.profile.MinecraftProfileProvider
import net.voxelpi.voxcloud.cloud.api.user.session.CloudUserSessionService
import net.voxelpi.voxcloud.cloud.api.vault.CloudVault
import net.voxelpi.voxcloud.controller.api.link.ControllerCloudLink
import org.jetbrains.annotations.ApiStatus

/**
 * Provides access to the controller cloud api.
 */
public object ControllerCloudProvider {

    /**
     * The [Controller] instance of this controller.
     */
    public val controller: Controller
        get() = _controller ?: throw IllegalStateException("No implementation of the VoxCloud controller API is loaded")

    /**
     * The [CloudVault] of the cloud.
     */
    public val vault: CloudVault
        get() = controller.cloudVault

    /**
     * The [CloudCache] of the cloud.
     */
    public val cache: CloudCache
        get() = controller.cloudCache

    /**
     * The [ControllerCloudLink] of the cloud.
     */
    public val link: ControllerCloudLink
        get() = controller.cloudLink

    /**
     * The minecraft profile provider of the cloud.
     */
    public val minecraftProfileProvider: MinecraftProfileProvider
        get() = controller.minecraftProfileProvider

    /**
     * The user session service of the cloud.
     */
    public val userSessionService: CloudUserSessionService
        get() = controller.cloudUserSessionService

    /**
     * The user service of the cloud.
     */
    public val userService: CloudUserService
        get() = controller.cloudUserService

    //region Internals
    private var _controller: Controller? = null

    @ApiStatus.Internal
    public fun register(controller: Controller) {
        CloudProvider.register(controller)
        this._controller = controller
    }

    @ApiStatus.Internal
    public fun unregister() {
        this._controller = null
        CloudProvider.unregister()
    }
    //endregion
}
