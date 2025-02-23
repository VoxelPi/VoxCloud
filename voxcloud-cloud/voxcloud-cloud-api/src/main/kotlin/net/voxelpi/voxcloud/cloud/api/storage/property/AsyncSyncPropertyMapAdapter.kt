package net.voxelpi.voxcloud.cloud.api.storage.property

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.storage.property.state.MutablePropertyMapPatch
import net.voxelpi.voxcloud.cloud.api.storage.property.state.MutablePropertyMapState

public class AsyncSyncPropertyMapAdapter(
    private val propertyMap: PropertyMap,
) : AsyncPropertyMap {

    override suspend fun <T> set(property: Property<T>, value: T) {
        propertyMap[property] = value
    }

    override suspend fun remove(property: Key) {
        propertyMap.remove(property)
    }

    override suspend fun modify(action: suspend MutablePropertyMapPatch.() -> Unit) {
        propertyMap.modify(action)
    }

    override suspend fun contains(property: Property<*>): Boolean {
        return property in propertyMap
    }

    override suspend fun contains(key: Key): Boolean {
        return key in propertyMap
    }

    override suspend fun <T> get(property: Property<T>): T? {
        return propertyMap[property]
    }

    override suspend fun state(): MutablePropertyMapState {
        return propertyMap.state()
    }
}
