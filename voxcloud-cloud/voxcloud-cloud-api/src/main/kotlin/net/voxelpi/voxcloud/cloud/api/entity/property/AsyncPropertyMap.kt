package net.voxelpi.voxcloud.cloud.api.entity.property

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.entity.property.data.Property
import net.voxelpi.voxcloud.cloud.api.entity.property.state.MutablePropertyMapPatch

/**
 * A mutable storage for data of a cloud object.
 */
public interface AsyncPropertyMap : AsyncPropertyMapView {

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
}
