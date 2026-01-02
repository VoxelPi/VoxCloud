package net.voxelpi.voxcloud.cloud.api.entity.tag

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.entity.tag.state.TagSetState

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
    public suspend fun clear(): Set<Key>

    /**
     * Returns an async api instance of this tag set.
     */
    public override fun async(): AsyncTagSet {
        return AsyncAdapter(this)
    }

    private class AsyncAdapter(
        val tagSet: TagSet,
    ) : AsyncTagSet {
        override suspend fun add(tag: Key): Boolean {
            return tagSet.add(tag)
        }

        override suspend fun remove(tag: Key): Boolean {
            return tagSet.remove(tag)
        }

        override suspend fun addAll(tags: Collection<Key>): Int {
            return tagSet.addAll(tags)
        }

        override suspend fun removeAll(tags: Collection<Key>): Int {
            return tagSet.removeAll(tags)
        }

        override suspend fun clear(): Set<Key> {
            return tagSet.clear()
        }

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
