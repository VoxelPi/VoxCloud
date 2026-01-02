package net.voxelpi.voxcloud.cloud.api.entity.event

import net.voxelpi.voxcloud.cloud.api.entity.CloudEntity
import net.voxelpi.voxcloud.cloud.api.entity.tag.state.TagSetState

@JvmRecord
public data class CloudEntityTagsUpdateEvent(
    override val entity: CloudEntity,
    val before: TagSetState,
    val after: TagSetState,
) : CloudEntityUpdateEvent
