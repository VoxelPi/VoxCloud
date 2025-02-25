package net.voxelpi.voxcloud.cloud.api.storage.tag

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.storage.tag.state.MutableTagSetState

/**
 * An immutable view of a set of tags.
 */
public interface TagSetView {

    /**
     * Returns the current size of the tag set.
     */
    public val size: Int

    /**
     * Checks if the tag set contains the given [tag].
     */
    public operator fun contains(tag: Key): Boolean

    /**
     * Gets the current state of the tag set.
     */
    public fun state(): MutableTagSetState

    /**
     * Gets the current state of the tag set but without ephemeral tags.
     */
    public fun persistentState(): MutableTagSetState {
        val state = state()
        state.data.removeAll { it.value().startsWith("temp/") }
        return state
    }
}
