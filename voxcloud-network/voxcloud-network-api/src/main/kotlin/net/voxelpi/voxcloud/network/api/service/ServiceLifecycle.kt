package net.voxelpi.voxcloud.network.api.service

/**
 * The lifecycle states of a service.
 */
enum class ServiceLifecycle {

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
        fun fromId(id: String): ServiceLifecycle? {
            return entries.find { it.id == id }
        }
    }
}
