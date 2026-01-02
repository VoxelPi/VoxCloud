package net.voxelpi.voxcloud.cloud.entity.tag

import io.lettuce.core.api.coroutines
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toSet
import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategory

abstract class AbstractEntityTagIndex(
    val cache: CloudCache,
    val category: CloudEntityCategory.Identified,
    val tag: Key,
) {

    protected val indexKey = "tags:${category.id}:$tag"

    suspend fun queryVersion(): Long {
        return cache.connection.coroutines().get("$indexKey:version")?.toLong() ?: 0
    }

    suspend fun querySize(): Int {
        return cache.connection.coroutines().scard("$indexKey:index")?.toInt() ?: 0
    }

    suspend fun queryContains(cloudId: CloudId): Boolean {
        return cache.connection.coroutines().sismember("$indexKey:index", cloudId.qualifier) == true
    }

    suspend fun queryEntries(): Set<CloudId> {
        return cache.connection.coroutines().smembers("$indexKey:index").map(CloudId::fromQualifier).toSet()
    }
}
