package net.voxelpi.voxcloud.cloud.api.entity.tag

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.entity.tag.state.TagSetState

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
     * Check if the tag set contains all the given [tags].
     */
    public fun containsAll(tags: Collection<Key>): Boolean

    /**
     * Gets the current state of the tag set.
     */
    public fun state(): TagSetState

    /**
     * Gets the current state of the tag set but without ephemeral tags.
     */
    public fun persistentState(): TagSetState {
        val state = state().mutableCopy()
        state.data.removeAll { it.value().startsWith("temp/") }
        return state
    }

    /**
     * Returns an async api instance of this tag set view.
     */
    public fun async(): AsyncTagSetView {
        return AsyncAdapter(this)
    }

    private class AsyncAdapter(
        val tagSet: TagSetView,
    ) : AsyncTagSetView {
        override suspend fun size(): Int {
            return tagSet.size
        }

        override suspend fun contains(tag: Key): Boolean {
            return tag in tagSet
        }

        override suspend fun state(): TagSetState {
            return tagSet.state()
        }
    }
}
