package net.voxelpi.voxcloud.cloud.entity

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.entity.AsyncCloudEntity
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategory
import net.voxelpi.voxcloud.cloud.api.link.CloudLink
import net.voxelpi.voxcloud.cloud.entity.property.RemoteEntityPropertyMap
import net.voxelpi.voxcloud.cloud.entity.tag.RemoteEntityTagSet

class RemoteCloudEntity(
    private val cache: CloudCache,
    private val link: CloudLink,
    private val entityService: CloudEntityServiceImpl,
    override val id: CloudId,
    override val category: CloudEntityCategory,
) : AsyncCloudEntity {

    override val properties: RemoteEntityPropertyMap = RemoteEntityPropertyMap(cache, link, entityService, category, id)

    override val tags: RemoteEntityTagSet = RemoteEntityTagSet(cache, link, entityService, category, id)
}
