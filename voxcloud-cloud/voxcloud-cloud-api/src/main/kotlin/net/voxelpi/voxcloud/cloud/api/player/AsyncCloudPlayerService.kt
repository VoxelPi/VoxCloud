package net.voxelpi.voxcloud.cloud.api.player

import net.kyori.adventure.identity.Identified
import net.voxelpi.mclib.api.profile.MinecraftIdentity
import java.util.UUID

/**
 * Async API to manage all players that are currently online on the cloud network.
 */
public interface AsyncCloudPlayerService {

    /**
     * Checks if a player with the given [uniqueId] is currently online.
     */
    public fun isOnline(uniqueId: UUID): Boolean

    /**
     * Checks if a player with the given [username] is currently online.
     */
    public fun isOnline(username: String): Boolean

    /**
     * Checks if a player represented by the given [identity] is currently online.
     */
    public fun isOnline(identity: Identified): Boolean {
        return isOnline(identity.identity().uuid())
    }

    /**
     * Returns the cloud player with the given [uniqueId] or null if no such player exists.
     */
    public fun player(uniqueId: UUID): AsyncCloudPlayer?

    /**
     * Returns the cloud player with the given [username] or null if no such player exists.
     */
    public fun player(username: String): AsyncCloudPlayer?

    /**
     * Returns the cloud player with the given [identity] or null if no such player exists.
     */
    public fun player(identity: Identified): AsyncCloudPlayer?

    /**
     * Returns all players currently online on the network.
     */
    public fun players(): Collection<AsyncCloudPlayer>

    /**
     * Returns the minecraft identities of all players that are currently online on the network.
     */
    public fun playerIdentities(): Set<MinecraftIdentity>
}
