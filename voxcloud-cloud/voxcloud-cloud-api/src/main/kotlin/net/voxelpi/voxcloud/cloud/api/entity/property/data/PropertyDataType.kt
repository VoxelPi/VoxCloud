package net.voxelpi.voxcloud.cloud.api.entity.property.data

import com.google.gson.Gson
import com.google.gson.JsonElement

/**
 * The data type, of a property of a storage.
 */
public abstract class PropertyDataType<T> {

    /**
     * Serializes the value to a json element.
     */
    public abstract fun serializeValue(value: T, gson: Gson): JsonElement

    /**
     * Deserializes a value from a json element.
     */
    public abstract fun deserializeValue(value: JsonElement, gson: Gson): T
}
