package net.voxelpi.voxcloud.cloud.entity.tag

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategory
import net.voxelpi.voxcloud.cloud.api.entity.tag.AsyncTagIndex

class RemoteEntityTagIndex(
    cache: CloudCache,
    category: CloudEntityCategory.Identified,
    tag: Key,
) : AbstractEntityTagIndex(cache, category, tag), AsyncTagIndex {

    suspend fun version(): Long {
        return queryVersion()
    }

    override suspend fun size(): Int {
        return querySize()
    }

    override suspend fun contains(cloudId: CloudId): Boolean {
        return queryContains(cloudId)
    }

    override suspend fun entries(): Set<CloudId> {
        return queryEntries()
    }
}
