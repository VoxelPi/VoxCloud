package net.voxelpi.voxcloud.cloud.api.storage.tag

import net.kyori.adventure.key.Key

/**
 * A set of tags.
 */
public interface TagSet : TagSetView {

    /**
     * Adds the given [tag] to the tag set.
     * @return If the tag was added to the set. If the tag was already in the set, false is returned.
     */
    public suspend fun add(tag: Key): Boolean

    /**
     * Removes the given [tag] from the tag set.
     * @return If the tag was removed from the set. If the tag was not in the set, false is returned.
     */
    public suspend fun remove(tag: Key): Boolean

    /**
     * Adds all the given [tags] to the tag set.
     * @return The number of tags added to the set.
     */
    public suspend fun addAll(tags: Collection<Key>): Int

    /**
     * Removes all the given [tags] from the tag set.
     * @return The number of tags removed from the set.
     */
    public suspend fun removeAll(tags: Collection<Key>): Int

    /**
     * Clears the tag set.
     */
    public suspend fun clear()

    /**
     * Returns an async api instance of this tag set.
     */
    public fun async(): AsyncTagSet {
        return AsyncSyncTagSetAdapter(this)
    }
}
