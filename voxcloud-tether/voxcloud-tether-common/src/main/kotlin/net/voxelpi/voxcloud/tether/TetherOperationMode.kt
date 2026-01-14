package net.voxelpi.voxcloud.tether

import com.google.gson.JsonElement
import net.kyori.adventure.key.Key

sealed interface TetherOperationMode {

    /**
     * The instance is managed by the controller.
     */
    data object Managed : TetherOperationMode

    /**
     * The instance is not started by the cloud.
     */
    @JvmRecord
    data class External(
        val name: String,
        val properties: Map<Key, JsonElement>,
        val tags: Set<Key>,
    ) : TetherOperationMode
}
