package net.voxelpi.voxcloud.cloud.api.player

import java.util.UUID

/**
 * Async API to manage all players that are currently online on the cloud network.
 */
public interface AsyncCloudPlayerService {

    /**
     * Checks if a player with the given [uniqueId] is currently online.
     */
    public suspend fun isOnline(uniqueId: UUID): Boolean

    /**
     * Checks if a player with the given [username] is currently online.
     */
    public suspend fun isOnline(username: String): Boolean

    /**
     * Returns the cloud player with the given [uniqueId] or null if no such player exists.
     */
    public suspend fun player(uniqueId: UUID): AsyncCloudPlayer?

    /**
     * Returns the cloud player with the given [username] or null if no such player exists.
     */
    public suspend fun player(username: String): AsyncCloudPlayer?
}
