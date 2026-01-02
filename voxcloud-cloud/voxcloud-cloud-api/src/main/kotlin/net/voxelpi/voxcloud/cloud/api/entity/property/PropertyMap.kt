package net.voxelpi.voxcloud.cloud.api.entity.property

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.entity.property.data.Property
import net.voxelpi.voxcloud.cloud.api.entity.property.state.MutablePropertyMapPatch
import net.voxelpi.voxcloud.cloud.api.entity.property.state.PropertyMapState

/**
 * A mutable storage for data of a cloud object.
 */
public interface PropertyMap : PropertyMapView {

    /**
     * Modifies the data of the map.
     */
    public suspend fun modify(action: MutablePropertyMapPatch.() -> Unit)

    /**
     * Stores the given [value] for the given [property].
     */
    public suspend operator fun <T> set(property: Property<T>, value: T)

    /**
     * Removes the data that is stored for the given [property].
     */
    public suspend fun <T> remove(property: Property<T>) {
        remove(property.key)
    }

    /**
     * Removes the data that is stored for the given [property].
     */
    public suspend fun remove(property: Key)

    /**
     * Returns an async api instance of this property map.
     */
    public override fun async(): AsyncPropertyMap {
        return AsyncAdapter(this)
    }

    private class AsyncAdapter(
        val propertyMap: PropertyMap,
    ) : AsyncPropertyMap {

        override suspend fun <T> set(property: Property<T>, value: T) {
            propertyMap[property] = value
        }

        override suspend fun remove(property: Key) {
            propertyMap.remove(property)
        }

        override suspend fun modify(action: MutablePropertyMapPatch.() -> Unit) {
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

        override suspend fun state(): PropertyMapState {
            return propertyMap.state()
        }
    }
}
