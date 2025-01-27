package net.voxelpi.voxcloud.tether.api.player

import java.util.UUID

public interface TetherPlayerService {

    /**
     * Returns the [TetherPlayer] with the given [uniqueId].
     */
    public fun player(uniqueId: UUID): TetherPlayer?

    /**
     * Returns the [TetherPlayer] with the given [username].
     */
    public fun player(username: String): TetherPlayer?

    /**
     * Returns all players that are currently on the instance.
     */
    public fun players(): Collection<TetherPlayer>
}
