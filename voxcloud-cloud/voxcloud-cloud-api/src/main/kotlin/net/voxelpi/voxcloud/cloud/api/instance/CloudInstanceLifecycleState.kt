package net.voxelpi.voxcloud.cloud.api.instance

/**
 * The lifecycle states of an instance.
 */
public enum class CloudInstanceLifecycleState {

    /**
     * The instance has been started, but the tether has not yet been full initialized.
     */
    STARTING,

    /**
     * The instance is fully started, and the tether is fully operational.
     */
    STARTED,

    /**
     * The instance has begun to shut down, the tether is no longer fully operational.
     */
    STOPPING,

    /**
     * The instance is stopped.
     */
    STOPPED,
    ;

    public val id: String
        get() = name.lowercase()

    public companion object {
        public fun fromId(id: String): CloudInstanceLifecycleState? {
            return entries.find { it.id == id }
        }
    }
}
