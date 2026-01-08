package net.voxelpi.voxcloud.cloud.api.entity.state

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategory
import net.voxelpi.voxcloud.cloud.api.entity.property.state.MutablePropertyMapState
import net.voxelpi.voxcloud.cloud.api.entity.tag.state.MutableTagSetState

public class MutableCloudEntityState(
    override val id: CloudId,
    override val category: CloudEntityCategory,
    override val properties: MutablePropertyMapState = MutablePropertyMapState(),
    override val tags: MutableTagSetState = MutableTagSetState(),
) : CloudEntityState
