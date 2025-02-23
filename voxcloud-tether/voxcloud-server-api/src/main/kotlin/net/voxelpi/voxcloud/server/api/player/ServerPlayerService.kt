package net.voxelpi.voxcloud.server.api.player

import java.util.UUID

public interface ServerPlayerService {

    /**
     * The maximum number of players that can be on this server.
     */
    public val maxPlayerCount: Int

    /**
     * Returns the [ServerPlayer] with the given [uniqueId].
     */
    public fun player(uniqueId: UUID): ServerPlayer?

    /**
     * Returns the [ServerPlayer] with the given [username].
     */
    public fun player(username: String): ServerPlayer?

    /**
     * Returns all players that are currently on the server.
     */
    public fun players(): Collection<ServerPlayer>
}
