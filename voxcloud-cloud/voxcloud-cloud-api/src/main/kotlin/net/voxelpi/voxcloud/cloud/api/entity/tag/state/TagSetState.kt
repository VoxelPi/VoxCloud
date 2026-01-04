package net.voxelpi.voxcloud.cloud.api.entity.tag.state

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.entity.tag.TagSetView

public interface TagSetState : TagSetView {

    public val data: Set<Key>

    public fun mutableCopy(): MutableTagSetState {
        return MutableTagSetState(data.toMutableSet())
    }
}
