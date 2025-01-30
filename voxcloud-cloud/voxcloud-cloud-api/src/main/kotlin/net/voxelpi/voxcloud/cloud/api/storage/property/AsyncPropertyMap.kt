package net.voxelpi.voxcloud.cloud.api.storage.property

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.storage.property.state.MutablePropertyMapState

/**
 * Stores the state of properties remote.
 */
public interface AsyncPropertyMap {

    /**
     * Checks if the storages set data for the given [property].
     */
    public suspend operator fun contains(property: Property<*>): Boolean

    /**
     * Checks if the storage contains data for a property with the given [key].
     */
    public suspend operator fun contains(key: Key): Boolean

    /**
     * Returns the data that is stored for the given [property].
     * If no data is stored for that property, null is returned.
     */
    public suspend operator fun <T> get(property: Property<T>): T?

    /**
     * Gets the current state of the property mpa.
     */
    public suspend fun state(): MutablePropertyMapState

    public class SyncAdapter internal constructor(
        public val propertyMap: PropertyMap,
    ) : AsyncPropertyMap {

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

    public companion object {

        /**
         * Wraps a normal [PropertyMap] as an [AsyncPropertyMap].
         */
        public fun wrap(propertiesMap: PropertyMap): AsyncPropertyMap {
            return SyncAdapter(propertiesMap)
        }
    }
}
