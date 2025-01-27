package net.voxelpi.voxcloud.cloud.api.storage.property

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.storage.property.state.MutablePropertyMapState

/**
 * Stores the state of properties remote.
 */
public interface RemotePropertyMap {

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
}
