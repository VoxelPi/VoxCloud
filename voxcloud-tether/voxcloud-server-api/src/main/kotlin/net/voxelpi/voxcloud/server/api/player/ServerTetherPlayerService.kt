package net.voxelpi.voxcloud.server.api.player

import net.voxelpi.voxcloud.tether.api.player.TetherPlayerService
import java.util.UUID

public interface ServerTetherPlayerService : TetherPlayerService {

    /**
     * The maximum number of players that can be on this server.
     */
    public val maxPlayerCount: Int

    override fun player(uniqueId: UUID): ServerTetherPlayer?

    override fun player(username: String): ServerTetherPlayer?

    override fun players(): Collection<ServerTetherPlayer>
}
