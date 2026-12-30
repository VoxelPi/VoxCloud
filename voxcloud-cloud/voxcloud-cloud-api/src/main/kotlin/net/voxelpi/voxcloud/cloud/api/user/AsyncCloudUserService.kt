package net.voxelpi.voxcloud.cloud.api.user

import net.kyori.adventure.identity.Identified
import net.voxelpi.mclib.api.profile.MinecraftIdentity
import net.voxelpi.voxcloud.cloud.api.user.state.CloudUserState
import java.util.UUID

/**
 * Manages all cloud users.
 * A cloud user is a minecraft player that has previously played on the cloud network (or is currently playing).
 */
public interface AsyncCloudUserService {

    /**
     * Checks if a user with the given [uniqueId] exists.
     */
    public suspend fun exists(uniqueId: UUID): Boolean

    /**
     * Checks if a user with the given [username] exists.
     */
    public suspend fun exists(username: String): Boolean

    /**
     * Checks if a user with the given identity exists.
     */
    public suspend fun exists(identified: Identified): Boolean {
        return exists(identified.identity().uuid())
    }

    /**
     * Returns the cloud user with the given [uniqueId] or null if no such user exists.
     */
    public suspend fun user(uniqueId: UUID): AsyncCloudUser?

    /**
     * Returns the cloud user with the given [username] or null if no such user exists.
     */
    public suspend fun user(username: String): AsyncCloudUser?

    /**
     * Returns the cloud user with the given identity or null if no such user exists.
     */
    public suspend fun user(identified: Identified): AsyncCloudUser? {
        return user(identified.identity().uuid())
    }

    /**
     * Returns the cloud users for the given [uniqueIds].
     * If for a given unique id no cloud user exists, that unique id is skipped in the output list.
     */
    public suspend fun users(uniqueIds: Iterable<UUID>): Collection<AsyncCloudUser>

    /**
     * Returns the minecraft identities of all cloud users.
     */
    public fun userIdentities(): Collection<MinecraftIdentity>

    /**
     * Loads the cloud user state of the cloud user with the given [uniqueId], or null if no such user exists.
     */
    public suspend fun userState(uniqueId: UUID): CloudUserState?

    /**
     * Loads the cloud user state of the cloud user with the given [username], or null if no such user exists.
     */
    public suspend fun userState(username: String): CloudUserState?

    /**
     * Loads the cloud user state of the cloud user with the given [discordId], or null if no such user exists.
     */
    public suspend fun userState(discordId: Long): CloudUserState?

    /**
     * Returns the cloud user states of the users with the given [uniqueIds].
     * If for a given unique id no cloud user exists, that unique id is not present in the output map.
     */
    public suspend fun userStates(uniqueIds: Collection<UUID>): Map<UUID, CloudUserState>

    /**
     * Returns all known user states by UUID, using live states for online players
     * and loading offline users from the vault.
     */
    public suspend fun userStates(): Map<UUID, CloudUserState>
}
