package net.voxelpi.voxcloud.cloud.api.entity.event

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntity
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategory

public interface CloudEntityUpdateEvent : CloudEntityEvent {

    public val entity: CloudEntity

    override val entityCategory: CloudEntityCategory
        get() = entity.category

    override val entityId: CloudId
        get() = entity.id
}
