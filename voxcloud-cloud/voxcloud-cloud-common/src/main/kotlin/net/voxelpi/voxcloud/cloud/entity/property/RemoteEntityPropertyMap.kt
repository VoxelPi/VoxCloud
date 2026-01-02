package net.voxelpi.voxcloud.cloud.entity.property

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategory
import net.voxelpi.voxcloud.cloud.api.entity.property.AsyncPropertyMap
import net.voxelpi.voxcloud.cloud.api.entity.property.data.Property
import net.voxelpi.voxcloud.cloud.api.entity.property.state.MutablePropertyMapPatch
import net.voxelpi.voxcloud.cloud.api.entity.property.state.PropertyMapState
import net.voxelpi.voxcloud.cloud.api.link.CloudLink
import net.voxelpi.voxcloud.cloud.entity.CloudEntityServiceImpl

class RemoteEntityPropertyMap(
    cache: CloudCache,
    link: CloudLink,
    entityService: CloudEntityServiceImpl,
    category: CloudEntityCategory,
    id: CloudId,
) : AbstractEntityPropertyMap(cache, link, entityService, category, id), AsyncPropertyMap {

    suspend fun version(): Long {
        return cacheQueryVersion()
    }

    override suspend fun contains(key: Key): Boolean {
        return cacheQueryContains(key)
    }

    override suspend fun <T> get(property: Property<T>): T? {
        return cacheQueryProperty(property)
    }

    override suspend fun state(): PropertyMapState {
        return cacheQueryState()
    }

    override suspend fun modify(action: MutablePropertyMapPatch.() -> Unit) {
        // Modify cache data.
        val (result, patch) = cacheModifyProperties(action)

        // Send event to cloud.
        linkModifyProperties(patch, result.version)
    }

    override suspend fun <T> set(property: Property<T>, value: T) {
        cacheModifyProperties {
            this[property] = value
        }
    }

    override suspend fun remove(property: Key) {
        cacheModifyProperties {
            remove(property)
        }
    }
}
