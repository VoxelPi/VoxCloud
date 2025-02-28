package net.voxelpi.voxcloud.cloud.api.storage.tag

import io.lettuce.core.api.coroutines
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toSet
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache

public class RemoteTag(
    private val cloudCache: CloudCache,
    public val key: String,
) : AsyncTag {

    override suspend fun size(): Int {
        return (cloudCache.connection.coroutines().scard(key) ?: 0L).toInt()
    }

    override suspend fun entries(): Set<CloudId> {
        return cloudCache.connection.coroutines().smembers(key).map(CloudId::fromQualifier).toSet()
    }

    override suspend fun contains(cloudId: CloudId): Boolean {
        return cloudCache.connection.coroutines().sismember(key, cloudId.qualifier) == true
    }
}
