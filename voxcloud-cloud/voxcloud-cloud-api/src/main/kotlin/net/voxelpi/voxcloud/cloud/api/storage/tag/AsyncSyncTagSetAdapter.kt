package net.voxelpi.voxcloud.cloud.api.storage.tag

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.storage.tag.state.MutableTagSetState

public class AsyncSyncTagSetAdapter(
    private val tagSet: TagSet,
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

    override suspend fun clear() {
        return tagSet.clear()
    }

    override suspend fun size(): Int {
        return tagSet.size
    }

    override suspend fun contains(tag: Key): Boolean {
        return tag in tagSet
    }

    override suspend fun state(): MutableTagSetState {
        return tagSet.state()
    }
}
