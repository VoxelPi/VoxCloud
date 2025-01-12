package net.voxelpi.voxcloud.cloud.api.instance

/**
 * The type of instance platform.
 */
public enum class InstancePlatformType {
    PROXY,
    SERVER,
    ;

    /**
     * The id of the type.
     */
    public val id: String
        get() = name.lowercase()

    public companion object {

        /**
         * Returns the instance platform type with the given [id].
         * If no such type exists, null is returned.
         */
        public fun fromId(id: String): InstancePlatformType? {
            return entries.find { it.id == id }
        }
    }
}
