package net.voxelpi.voxcloud.cloud.api.entity.property.data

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
) {

    public companion object {

        /**
         * Creates a persistent property.
         * @param namespace The namespace of the property.
         * @param name The name of the property.
         * @param dataType The data type of the property.
         */
        public fun <T> persistent(namespace: String, name: String, dataType: PropertyDataType<T>): Property<T> {
            return Property(Key.key(namespace, name), dataType)
        }

        /**
         * Creates an ephemeral property. Ephemeral properties name start with 'temp/'.
         * @param namespace The namespace of the property.
         * @param name The name of the property.
         * @param dataType The data type of the property.
         */
        public fun <T> ephemeral(namespace: String, name: String, dataType: PropertyDataType<T>): Property<T> {
            return Property(Key.key(namespace, "temp/$name"), dataType)
        }
    }
}
