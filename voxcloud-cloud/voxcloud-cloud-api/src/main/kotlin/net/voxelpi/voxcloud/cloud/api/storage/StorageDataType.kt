package net.voxelpi.voxcloud.cloud.api.storage

import com.google.gson.JsonElement

/**
 * The data type, of a property of a storage.
 */
public abstract class StorageDataType<T> {

    /**
     * Serializes the value to a json element.
     */
    public abstract fun serializeValue(value: T): JsonElement

    /**
     * Deserializes a value from a json element.
     */
    public abstract fun deserializeValue(value: JsonElement): T
}
