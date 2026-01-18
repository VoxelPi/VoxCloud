package net.voxelpi.voxcloud.cloud.api.instance.server.state

import net.voxelpi.voxcloud.cloud.api.entity.property.state.PropertyMapState
import net.voxelpi.voxcloud.cloud.api.entity.state.CloudEntityState
import net.voxelpi.voxcloud.cloud.api.entity.tag.state.TagSetState
import net.voxelpi.voxcloud.cloud.api.instance.server.CloudServerView

public interface CloudServerState : CloudServerView {

    override val entity: CloudEntityState

    override val properties: PropertyMapState

    override val tags: TagSetState

    public fun mutableCopy(): MutableCloudServerState
}
