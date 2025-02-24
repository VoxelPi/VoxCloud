package net.voxelpi.voxcloud.cloud.api.user

import net.kyori.adventure.identity.Identified
import net.kyori.adventure.identity.Identity
import net.voxelpi.mclib.api.profile.MinecraftProfileSnapshot
import net.voxelpi.voxcloud.cloud.api.storage.property.PropertyMapView
import net.voxelpi.voxcloud.cloud.api.storage.tag.TagSetView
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

    /**
     * The [MinecraftProfileSnapshot] of the user.
     */
    public suspend fun minecraftProfile(): MinecraftProfileSnapshot

    /**
     * The property map of the user.
     */
    public suspend fun properties(): PropertyMapView

    /**
     * The tag set of the user.
     */
    public suspend fun tags(): TagSetView

    /**
     * Returns if the user is currently online.
     */
    public fun isOnline(): Boolean

    override fun identity(): Identity {
        return Identity.identity(uniqueId)
    }
}
