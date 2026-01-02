package net.voxelpi.voxcloud.cloud.api.entity

import net.voxelpi.voxcloud.cloud.api.entity.property.AsyncPropertyMap
import net.voxelpi.voxcloud.cloud.api.entity.tag.AsyncTagSet

public interface AsyncCloudEntity : AsyncCloudEntityView {

    override val properties: AsyncPropertyMap

    override val tags: AsyncTagSet
}
