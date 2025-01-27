package net.voxelpi.voxcloud.cloud.api.storage.property

import net.kyori.adventure.key.Key

/**
 * A key for an entry in a cloud storage.
 * @property key The key under which the value is stored.
 * @property dataType The datatype of the stored value.
 */
@JvmRecord
public data class Property<T>(
    public val key: Key,
    public val dataType: PropertyDataType<T>,
)
