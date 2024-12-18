package net.voxelpi.voxcloud.network.user

import java.util.UUID

/**
 * A user that has been at least once been online on the network.
 */
interface NetworkUser {

    /**
     * The unique id of the user.
     */
    val uniqueId: UUID

    /**
     * The username of the user.
     */
    val username: String

    /**
     * A user that has been at least once been online on the network, but is currently offline.
     */
    interface Offline : NetworkUser
}
