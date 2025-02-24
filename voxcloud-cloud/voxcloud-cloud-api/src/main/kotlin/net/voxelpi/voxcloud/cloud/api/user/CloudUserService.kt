package net.voxelpi.voxcloud.cloud.api.user

import net.voxelpi.mclib.api.profile.MinecraftIdentity
import java.util.UUID

/**
 * Manages all cloud users.
 * A cloud user is a minecraft player that has previously played on the cloud network (or is currently playing).
 */
public interface CloudUserService {

    /**
     * Checks if a user with the given [uniqueId] exists.
     */
    public suspend fun exists(uniqueId: UUID): Boolean

    /**
     * Checks if a user with the given [username] exists.
     */
    public suspend fun exists(username: String): Boolean

    /**
     * Returns the cloud user with the given [uniqueId] or null if no such user exists.
     */
    public suspend fun user(uniqueId: UUID): CloudUser?

    /**
     * Returns the cloud user with the given [username] or null if no such user exists.
     */
    public suspend fun user(username: String): CloudUser?

    /**
     * Returns the minecraft identities of all cloud users.
     */
    public fun userIdentities(): Collection<MinecraftIdentity>
}
