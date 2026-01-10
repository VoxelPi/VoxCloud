package net.voxelpi.voxcloud.cloud.api.entity.state

import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityView
import net.voxelpi.voxcloud.cloud.api.entity.property.state.PropertyMapState
import net.voxelpi.voxcloud.cloud.api.entity.tag.state.TagSetState

public interface CloudEntityState : CloudEntityView {

    override val properties: PropertyMapState

    override val tags: TagSetState

    public fun mutableCopy(): MutableCloudEntityState {
        return MutableCloudEntityState(id, category, properties.mutableCopy(), tags.mutableCopy())
    }
}
