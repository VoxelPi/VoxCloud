package net.voxelpi.voxcloud.cloud.api.entity

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.property.AsyncPropertyMap
import net.voxelpi.voxcloud.cloud.api.entity.property.PropertyMap
import net.voxelpi.voxcloud.cloud.api.entity.tag.AsyncTagSet
import net.voxelpi.voxcloud.cloud.api.entity.tag.TagSet

public interface CloudEntity : CloudEntityView {

    override val properties: PropertyMap

    override val tags: TagSet

    /**
     * Returns an async api instance of this cloud entity.
     */
    override fun async(): AsyncCloudEntity {
        return AsyncAdapter(this)
    }

    private class AsyncAdapter(
        val entity: CloudEntity,
    ) : AsyncCloudEntity {

        override val id: CloudId
            get() = entity.id

        override val category: CloudEntityCategory
            get() = entity.category

        override val properties: AsyncPropertyMap
            get() = entity.properties.async()

        override val tags: AsyncTagSet
            get() = entity.tags.async()
    }
}
