package net.voxelpi.voxcloud.server.api.player

import net.kyori.adventure.identity.Identified
import net.voxelpi.voxcloud.cloud.api.player.CloudPlayerService
import java.util.UUID

public interface ServerPlayerService : CloudPlayerService {

    /**
     * Checks if a player with the given [uniqueId] is on this server.
     * Note that the player is online on the cloud, but on another server, false is returned.
     */
    override fun isOnline(uniqueId: UUID): Boolean

    /**
     * Checks if a player with the given [username] is on this server.
     * Note that the player is online on the cloud, but on another server, false is returned.
     */
    override fun isOnline(username: String): Boolean

    /**
     * Returns the [ServerPlayer] with the given [uniqueId].
     * Note that the player is online on the cloud, but on another server, null is returned.
     */
    override fun player(uniqueId: UUID): ServerPlayer?

    /**
     * Returns the [ServerPlayer] with the given [username].
     * Note that the player is online on the cloud, but on another server, null is returned.
     */
    override fun player(username: String): ServerPlayer?

    /**
     * Returns the [ServerPlayer] with the given [identity].
     * Note that the player is online on the cloud, but on another server, null is returned.
     */
    override fun player(identity: Identified): ServerPlayer?

    /**
     * Returns all [ServerPlayer] that are on this server.
     * Note that only players that are currently on this server are returned,
     * all other players on the cloud are ignored.
     */
    override fun players(): Collection<ServerPlayer>

    /**
     * The maximum number of players that can be on this server.
     */
    public val maxServerPlayerCount: Int
}
