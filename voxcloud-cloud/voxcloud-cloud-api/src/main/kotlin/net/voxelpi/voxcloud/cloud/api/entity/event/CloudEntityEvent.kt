package net.voxelpi.voxcloud.cloud.api.entity.event

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategory

public interface CloudEntityEvent {

    public val entityId: CloudId

    public val entityCategory: CloudEntityCategory
}
