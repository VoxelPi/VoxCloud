package net.voxelpi.voxcloud.cloud.api.storage.property

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.storage.property.state.MutablePropertyMapPatch
import net.voxelpi.voxcloud.cloud.api.storage.property.state.MutablePropertyMapState

/**
 * A mutable storage for data of a cloud object.
 */
public interface MutableAsyncPropertyMap : AsyncPropertyMap {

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
     * Modifies the data of the map.
     */
    public suspend fun modify(action: suspend MutablePropertyMapPatch.() -> Unit)

    public class SyncAdapter internal constructor(
        public val propertyMap: MutablePropertyMap,
    ) : MutableAsyncPropertyMap {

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

        override suspend fun <T> set(property: Property<T>, value: T) {
            propertyMap[property] = value
        }

        override suspend fun remove(property: Key) {
            propertyMap.remove(property)
        }

        override suspend fun modify(action: suspend MutablePropertyMapPatch.() -> Unit) {
            propertyMap.modify(action)
        }
    }

    public companion object {

        /**
         * Wraps a normal [MutablePropertyMap] as an [MutableAsyncPropertyMap].
         */
        public fun wrap(propertiesMap: MutablePropertyMap): MutableAsyncPropertyMap {
            return SyncAdapter(propertiesMap)
        }
    }
}
