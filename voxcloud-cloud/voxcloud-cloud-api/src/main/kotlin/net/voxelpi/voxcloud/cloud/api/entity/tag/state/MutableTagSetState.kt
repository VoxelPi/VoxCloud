package net.voxelpi.voxcloud.cloud.api.entity.tag.state

import net.kyori.adventure.key.Key

public class MutableTagSetState(
    override val data: MutableSet<Key> = mutableSetOf(),
) : TagSetState {

    override val size: Int
        get() = data.size

    override fun contains(tag: Key): Boolean {
        return tag in data
    }

    override fun containsAll(tags: Collection<Key>): Boolean {
        return data.containsAll(tags)
    }

    override fun state(): TagSetState {
        return MutableTagSetState(data.toMutableSet())
    }

    public fun add(tag: Key): Boolean {
        return data.add(tag)
    }

    public fun remove(tag: Key): Boolean {
        return data.remove(tag)
    }

    public fun addAll(tags: Collection<Key>): Int {
        val newTags = tags.toSet() - data
        data.addAll(tags)
        return newTags.size
    }

    public fun removeAll(tags: Collection<Key>): Int {
        val removedTags = tags.toSet().intersect(data)
        data.removeAll(tags.toSet())
        return removedTags.size
    }

    public fun clear(): Set<Key> {
        val values = data.toSet()
        data.clear()
        return values
    }

    public fun removeEphemeralTags() {
        data.removeAll { it.value().startsWith("temp/") }
    }

    override fun toString(): String {
        return data.joinToString(separator = ", ", prefix = "[", postfix = "]") { it.asString() }
    }
}
