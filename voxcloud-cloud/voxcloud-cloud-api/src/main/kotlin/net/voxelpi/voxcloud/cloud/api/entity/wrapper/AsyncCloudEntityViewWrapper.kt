package net.voxelpi.voxcloud.cloud.api.entity.wrapper

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.AsyncCloudEntityView
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategory
import net.voxelpi.voxcloud.cloud.api.entity.property.AsyncPropertyMapView
import net.voxelpi.voxcloud.cloud.api.entity.tag.AsyncTagSetView

public interface AsyncCloudEntityViewWrapper : AsyncCloudEntityView {

    public val entity: AsyncCloudEntityView

    override val id: CloudId
        get() = entity.id

    override val category: CloudEntityCategory
        get() = entity.category

    override val properties: AsyncPropertyMapView
        get() = entity.properties

    override val tags: AsyncTagSetView
        get() = entity.tags
}
