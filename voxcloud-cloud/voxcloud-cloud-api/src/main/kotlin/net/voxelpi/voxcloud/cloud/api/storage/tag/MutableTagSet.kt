package net.voxelpi.voxcloud.cloud.api.storage.tag

import net.kyori.adventure.key.Key

public interface MutableTagSet : TagSet {

    public suspend fun add(element: Key): Boolean

    public suspend fun remove(element: Key): Boolean

    public suspend fun addAll(elements: Collection<Key>): Boolean

    public suspend fun removeAll(elements: Collection<Key>): Boolean

    public suspend fun retainAll(elements: Collection<Key>): Boolean

    public suspend fun clear()
}
