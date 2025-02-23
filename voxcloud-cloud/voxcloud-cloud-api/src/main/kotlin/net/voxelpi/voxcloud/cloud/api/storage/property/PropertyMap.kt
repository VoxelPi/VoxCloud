package net.voxelpi.voxcloud.cloud.api.storage.property

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.storage.property.state.MutablePropertyMapPatch

/**
 * A mutable storage for data of a cloud object.
 */
public interface PropertyMap : PropertyMapView {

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

    /**
     * Returns an async api instance of this property map.
     */
    public fun async(): AsyncPropertyMap {
        return AsyncSyncPropertyMapAdapter(this)
    }
}
