package net.voxelpi.voxcloud.cloud.api.player.state

import net.voxelpi.voxcloud.cloud.api.entity.property.state.PropertyMapState
import net.voxelpi.voxcloud.cloud.api.entity.state.CloudEntityState
import net.voxelpi.voxcloud.cloud.api.entity.tag.state.TagSetState
import net.voxelpi.voxcloud.cloud.api.entity.wrapper.CloudEntityViewWrapper
import net.voxelpi.voxcloud.cloud.api.player.CloudPlayerView

public interface CloudPlayerState : CloudPlayerView, CloudEntityViewWrapper {

    override val entity: CloudEntityState

    override val properties: PropertyMapState

    override val tags: TagSetState

    public fun mutableCopy(): MutableCloudPlayerState {
        return MutableCloudPlayerState(entity.mutableCopy())
    }
}
