package net.voxelpi.voxcloud.cloud.api.user

import java.util.UUID

/**
 * A user that has been at least once been online on the network.
 */
public interface CloudUser {

    /**
     * The unique id of the user.
     */
    public val uniqueId: UUID

    /**
     * The username of the user.
     */
    public val username: String
}
