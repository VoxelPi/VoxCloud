package net.voxelpi.voxcloud.cloud.api.player

import net.voxelpi.mclib.api.profile.MinecraftIdentity
import java.util.UUID

/**
 * Manages all players that are currently online on the cloud network.
 */
public interface CloudPlayerService {

    /**
     * Checks if a player with the given [uniqueId] is currently online.
     */
    public fun isOnline(uniqueId: UUID): Boolean

    /**
     * Checks if a player with the given [username] is currently online.
     */
    public fun isOnline(username: String): Boolean

    /**
     * Returns the cloud player with the given [uniqueId] or null if no such player exists.
     */
    public fun player(uniqueId: UUID): CloudPlayer?

    /**
     * Returns the cloud player with the given [username] or null if no such player exists.
     */
    public fun player(username: String): CloudPlayer?

    /**
     * Returns all players that are currently online
     */
    public fun players(): Collection<CloudPlayer>

    /**
     * Returns the minecraft identities of all players that are currently online on the network.
     */
    public fun playerIdentities(): Collection<MinecraftIdentity>
}
