package net.voxelpi.voxcloud.cloud.api.instance

/**
 * The lifecycle states of a service.
 */
enum class CloudInstanceLifecycleState {

    /**
     * The service process has been started, but the platform has not yet been full initialized.
     */
    STARTING,

    /**
     * The service is fully started, and ready for usage.
     */
    STARTED,

    /**
     * The service has begun to shut down.
     */
    STOPPING,

    /**
     * The service fully stopped.
     */
    STOPPED,
    ;

    val id: String
        get() = name.lowercase()

    companion object {
        fun fromId(id: String): CloudInstanceLifecycleState? {
            return entries.find { it.id == id }
        }
    }
}
