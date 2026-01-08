package net.voxelpi.voxcloud.cloud.api.entity.wrapper

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategory
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityView
import net.voxelpi.voxcloud.cloud.api.entity.property.PropertyMapView
import net.voxelpi.voxcloud.cloud.api.entity.tag.TagSetView

public interface CloudEntityViewWrapper : CloudEntityView {

    public val entity: CloudEntityView

    override val id: CloudId
        get() = entity.id

    override val category: CloudEntityCategory
        get() = entity.category

    override val properties: PropertyMapView
        get() = entity.properties

    override val tags: TagSetView
        get() = entity.tags
}
