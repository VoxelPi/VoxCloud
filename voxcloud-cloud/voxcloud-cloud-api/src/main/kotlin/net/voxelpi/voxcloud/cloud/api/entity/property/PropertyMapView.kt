package net.voxelpi.voxcloud.cloud.api.entity.property

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.entity.property.data.Property
import net.voxelpi.voxcloud.cloud.api.entity.property.state.MutablePropertyMapState
import net.voxelpi.voxcloud.cloud.api.entity.property.state.PropertyMapState

/**
 * Stores the state of properties.
 */
public interface PropertyMapView {

    /**
     * Checks if the storages set data for the given [property].
     */
    public operator fun contains(property: Property<*>): Boolean {
        return contains(property.key)
    }

    /**
     * Checks if the storage contains data for a property with the given [key].
     */
    public operator fun contains(key: Key): Boolean

    /**
     * Returns the data that is stored for the given [property].
     * If no data is stored for that property, null is returned.
     */
    public operator fun <T> get(property: Property<T>): T?

    /**
     * Gets the current state of the property mpa.
     */
    public fun state(): MutablePropertyMapState

    /**
     * Gets the current state of the property map but without ephemeral properties.
     */
    public fun persistentState(): PropertyMapState {
        val state = state()
        state.data.keys.removeAll { it.value().startsWith("temp/") }
        return state
    }

    /**
     * Returns an async api instance of this property map view.
     */
    public fun async(): AsyncPropertyMapView {
        return AsyncAdapter(this)
    }

    private class AsyncAdapter(
        val propertyMap: PropertyMapView,
    ) : AsyncPropertyMapView {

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
