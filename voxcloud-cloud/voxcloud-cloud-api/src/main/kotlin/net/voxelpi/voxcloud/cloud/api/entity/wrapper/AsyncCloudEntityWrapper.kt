package net.voxelpi.voxcloud.cloud.api.entity.wrapper

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.AsyncCloudEntity
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategory
import net.voxelpi.voxcloud.cloud.api.entity.property.AsyncPropertyMap
import net.voxelpi.voxcloud.cloud.api.entity.tag.AsyncTagSet

public interface AsyncCloudEntityWrapper : AsyncCloudEntity, AsyncCloudEntityViewWrapper {

    override val entity: AsyncCloudEntity

    override val id: CloudId
        get() = entity.id

    override val category: CloudEntityCategory
        get() = entity.category

    override val properties: AsyncPropertyMap
        get() = entity.properties

    override val tags: AsyncTagSet
        get() = entity.tags
}
