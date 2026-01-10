package net.voxelpi.voxcloud.cloud.api.entity.wrapper

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntity
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategory
import net.voxelpi.voxcloud.cloud.api.entity.property.PropertyMap
import net.voxelpi.voxcloud.cloud.api.entity.tag.TagSet

public interface CloudEntityWrapper : CloudEntity, CloudEntityViewWrapper {

    override val entity: CloudEntity

    override val id: CloudId
        get() = entity.id

    override val category: CloudEntityCategory
        get() = entity.category

    override val properties: PropertyMap
        get() = entity.properties

    override val tags: TagSet
        get() = entity.tags
}
