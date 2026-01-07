package net.voxelpi.voxcloud.controller.api

import net.voxelpi.event.EventScope
import net.voxelpi.voxcloud.cloud.api.CloudContext
import net.voxelpi.voxcloud.cloud.api.NodeCloudBridge
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.vault.CloudVault
import net.voxelpi.voxcloud.controller.api.link.ControllerCloudLink
import org.jetbrains.annotations.ApiStatus

/**
 * Provides access to the controller cloud api.
 */
public object ControllerCloudBridge : ControllerAccess {

    /**
     * The [Controller] instance of this controller.
     */
    public val node: Controller
        get() = _node ?: throw IllegalStateException("No implementation of the VoxCloud controller API is loaded")

    override val eventScope: EventScope
        get() = node.eventScope

    override val cloud: CloudContext
        get() = node.cloud

    override val controller: ControllerContext
        get() = node.controller

    override val vault: CloudVault
        get() = node.vault

    override val cache: CloudCache
        get() = node.cache

    override val link: ControllerCloudLink
        get() = node.link

    //region Internals
    private var _node: Controller? = null

    @ApiStatus.Internal
    public fun register(controller: Controller) {
        NodeCloudBridge.register(controller)
        this._node = controller
    }

    @ApiStatus.Internal
    public fun unregister() {
        this._node = null
        NodeCloudBridge.unregister()
    }
    //endregion
}
