package net.voxelpi.voxcloud.controller.api

import net.voxelpi.voxcloud.cloud.api.CloudProvider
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
