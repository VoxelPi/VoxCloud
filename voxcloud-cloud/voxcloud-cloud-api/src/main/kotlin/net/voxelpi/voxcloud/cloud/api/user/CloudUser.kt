package net.voxelpi.voxcloud.cloud.api.user

import net.kyori.adventure.identity.Identified
import net.kyori.adventure.identity.Identity
import java.util.UUID

/**
 * A user that has been at least once been online on the network.
 */
public interface CloudUser : Identified {

    /**
     * The unique id of the user.
     */
    public val uniqueId: UUID

    /**
     * The username of the user.
     */
    public val username: String

    override fun identity(): Identity {
        return Identity.identity(uniqueId)
    }
}
