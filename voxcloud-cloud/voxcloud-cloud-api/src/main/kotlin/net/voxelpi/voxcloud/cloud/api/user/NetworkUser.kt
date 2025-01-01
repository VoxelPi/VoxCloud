package net.voxelpi.voxcloud.cloud.user

import java.util.UUID

/**
 * A user that has been at least once been online on the network.
 */
public interface NetworkUser {

    /**
     * The unique id of the user.
     */
    public val uniqueId: UUID

    /**
     * The username of the user.
     */
    public val username: String

    /**
     * A user that has been at least once been online on the network, but is currently offline.
     */
    public interface Offline : NetworkUser
}
