package net.voxelpi.voxcloud.cloud.api.storage

import net.kyori.adventure.key.Key

/**
 * A mutable storage for data of a cloud object.
 */
public interface MutableRemoteStorage : RemoteStorage {

    /**
     * Stores the given [value] for the given [key].
     */
    public suspend operator fun <T> set(key: StorageKey<T>, value: T)

    /**
     * Removes the data that is stored for the given [key].
     */
    public suspend fun <T> remove(key: StorageKey<T>) {
        remove(key.key)
    }

    /**
     * Removes the data that is stored for the given [key].
     */
    public suspend fun remove(key: Key)
}
