package net.voxelpi.voxcloud.cloud.api.entity.event

import net.voxelpi.voxcloud.cloud.api.entity.CloudEntity
import net.voxelpi.voxcloud.cloud.api.entity.property.state.PropertyMapState

@JvmRecord
public data class CloudEntityPropertiesUpdateEvent(
    override val entity: CloudEntity,
    val before: PropertyMapState,
    val after: PropertyMapState,
) : CloudEntityUpdateEvent
