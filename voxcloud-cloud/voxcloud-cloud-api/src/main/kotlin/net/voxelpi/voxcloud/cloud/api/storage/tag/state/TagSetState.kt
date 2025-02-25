package net.voxelpi.voxcloud.cloud.api.storage.tag.state

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.storage.tag.TagSetView

public interface TagSetState : TagSetView {

    public val data: Set<Key>

    public fun mutableCopy(): MutableTagSetState {
        return MutableTagSetState(data.toMutableSet())
    }
}
