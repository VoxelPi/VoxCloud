package net.voxelpi.voxcloud.cloud.api.user.data

import java.util.UUID

/**
 * Manages the data of users.
 */
public interface CloudUserDataService {

    /**
     * Checks if user data exists for the user with the given [uniqueId].
     */
    public suspend fun exists(uniqueId: UUID): Boolean

    /**
     * Loads the user data of the user with the given [uniqueId].
     */
    public suspend fun load(uniqueId: UUID): CloudUserData?

    /**
     * Loads the user data the users with the given [uniqueIds].
     */
    public suspend fun load(uniqueIds: Collection<UUID>): List<CloudUserData>

    /**
     * Loads the user data of the user with the given [username].
     */
    public suspend fun load(username: String): CloudUserData?

    /**
     * Saves the given [userData] of a user.
     */
    public suspend fun save(userData: CloudUserData)
}
