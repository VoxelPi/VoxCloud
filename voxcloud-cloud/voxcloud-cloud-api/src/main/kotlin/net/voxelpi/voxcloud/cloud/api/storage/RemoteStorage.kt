package net.voxelpi.voxcloud.cloud.api.storage

/**
 * A storage for data of a cloud object.
 */
public interface RemoteStorage {

    /**
     * Checks if the storages set data for the given [key].
     */
    public suspend operator fun contains(key: StorageKey<*>): Boolean

    /**
     * Returns the data that is stored for the given [key].
     * If no data is stored for that key, null is returned.
     */
    public suspend operator fun <T> get(key: StorageKey<T>): T?
}
