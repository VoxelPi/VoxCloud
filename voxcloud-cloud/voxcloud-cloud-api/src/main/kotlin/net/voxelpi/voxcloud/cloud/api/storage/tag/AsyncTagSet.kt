package net.voxelpi.voxcloud.cloud.api.storage.tag

import net.kyori.adventure.key.Key

public interface AsyncTagSet : AsyncTagSetView {

    public suspend fun add(tag: Key): Boolean

    public suspend fun remove(tag: Key): Boolean

    public suspend fun addAll(tags: Collection<Key>): Int

    public suspend fun removeAll(tags: Collection<Key>): Int

    public suspend fun clear()
}
