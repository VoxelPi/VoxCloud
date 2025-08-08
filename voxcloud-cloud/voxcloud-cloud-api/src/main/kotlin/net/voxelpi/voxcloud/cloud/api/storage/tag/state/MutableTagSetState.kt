package net.voxelpi.voxcloud.cloud.api.storage.tag.state

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.storage.tag.TagSet

public class MutableTagSetState(
    override val data: MutableSet<Key> = mutableSetOf(),
) : TagSetState, TagSet {

    override val size: Int
        get() = data.size

    override fun contains(tag: Key): Boolean {
        return tag in data
    }

    override fun state(): MutableTagSetState {
        return MutableTagSetState(data.toMutableSet())
    }

    override suspend fun add(tag: Key): Boolean {
        return data.add(tag)
    }

    override suspend fun remove(tag: Key): Boolean {
        return data.remove(tag)
    }

    override suspend fun addAll(tags: Collection<Key>): Int {
        val newTags = tags.toSet() - data
        data.addAll(tags)
        return newTags.size
    }

    override suspend fun removeAll(tags: Collection<Key>): Int {
        val removedTags = tags.toSet().intersect(data)
        data.removeAll(tags)
        return removedTags.size
    }

    override suspend fun clear() {
        data.clear()
    }

    public fun removeEphemeralTags() {
        data.removeAll { it.value().startsWith("temp/") }
    }

    override fun toString(): String {
        return data.joinToString(separator = ", ", prefix = "[", postfix = "]") { it.asString() }
    }
}
