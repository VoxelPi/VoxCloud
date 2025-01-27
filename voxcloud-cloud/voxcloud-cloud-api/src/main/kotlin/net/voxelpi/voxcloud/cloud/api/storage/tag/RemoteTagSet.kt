package net.voxelpi.voxcloud.cloud.api.storage.tag

import net.kyori.adventure.key.Key

public interface RemoteTagSet {

    public suspend fun entries(): Set<Key>

    public suspend operator fun contains(key: Key): Boolean
}
