package net.voxelpi.voxcloud.tether.api

import net.voxelpi.voxcloud.cloud.api.CloudProvider
import org.jetbrains.annotations.ApiStatus

/**
 * Provides access to the tether cloud api.
 */
public object TetherCloudProvider {

    /**
     * The [Tether] instance of this tether.
     */
    public val tether: Tether
        get() = _tether ?: throw IllegalStateException("No implementation of the VoxCloud tether api is loaded.")

    //region Internals
    private var _tether: Tether? = null

    @ApiStatus.Internal
    public fun register(tether: Tether) {
        CloudProvider.register(tether)
        this._tether = tether
    }

    @ApiStatus.Internal
    public fun unregister() {
        this._tether = null
        CloudProvider.unregister()
    }
    //endregion
}
