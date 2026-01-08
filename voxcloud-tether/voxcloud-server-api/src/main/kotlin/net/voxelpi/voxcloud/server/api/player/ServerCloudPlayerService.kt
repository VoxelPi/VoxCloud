package net.voxelpi.voxcloud.server.api.player

import net.kyori.adventure.identity.Identified
import net.voxelpi.voxcloud.cloud.api.player.AsyncCloudPlayerService
import java.util.UUID

public interface ServerCloudPlayerService : AsyncCloudPlayerService {

    override fun player(uniqueId: UUID): ServerCloudPlayer?

    override fun player(username: String): ServerCloudPlayer?

    override fun player(identity: Identified): ServerCloudPlayer?

    /**
     * Checks if a player with the given [uniqueId] is on this server.
     */
    public fun isOnThisServer(uniqueId: UUID): Boolean

    /**
     * Checks if a player with the given [username] is on this server.
     */
    public fun isOnThisServer(username: String): Boolean

    /**
     * Returns the [ServerPlayer] with the given [uniqueId].
     */
    public fun serverPlayer(uniqueId: UUID): ServerPlayer?

    /**
     * Returns the [ServerPlayer] with the given [username].
     */
    public fun serverPlayer(username: String): ServerPlayer?

    /**
     * Returns the [ServerPlayer] with the given [identity].
     */
    public fun serverPlayer(identity: Identified): ServerPlayer?

    /**
     * Returns all [ServerPlayer] that are on this server.
     */
    public fun serverPlayers(): Collection<ServerPlayer>

    /**
     * The maximum number of players that can be on this server.
     */
    public val maxServerPlayerCount: Int
}
