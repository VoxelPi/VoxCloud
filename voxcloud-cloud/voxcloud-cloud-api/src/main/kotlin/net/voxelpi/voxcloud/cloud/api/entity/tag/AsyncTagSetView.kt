package net.voxelpi.voxcloud.cloud.api.entity.tag

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.entity.tag.state.TagSetState

/**
 * An async, immutable view of a set of tags.
 */
public interface AsyncTagSetView {

    /**
     * Returns the current size of the tag set.
     */
    public suspend fun size(): Int

    /**
     * Checks if the tag set contains the given [tag].
     */
    public suspend operator fun contains(tag: Key): Boolean

    /**
     * Gets the current state of the tag set.
     */
    public suspend fun state(): TagSetState
}
