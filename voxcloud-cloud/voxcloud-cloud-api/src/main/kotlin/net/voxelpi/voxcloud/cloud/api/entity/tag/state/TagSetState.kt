package net.voxelpi.voxcloud.cloud.api.entity.tag.state

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.entity.tag.TagSetView

public interface TagSetState : TagSetView {

    public val data: Set<Key>

    /**
     * Creates a mutable copy of this tag set state.
     */
    public fun mutableCopy(): MutableTagSetState {
        return MutableTagSetState(data.toMutableSet())
    }

    /**
     * Creates a modified copy of this tag set state.
     */
    public fun modify(action: (MutableTagSetState) -> Unit): TagSetState {
        return mutableCopy().apply(action)
    }
}
