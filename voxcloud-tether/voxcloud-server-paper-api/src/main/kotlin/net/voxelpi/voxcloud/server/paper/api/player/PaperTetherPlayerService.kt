package net.voxelpi.voxcloud.server.paper.api.player

import net.voxelpi.voxcloud.server.api.player.ServerTetherPlayerService
import org.bukkit.entity.Player
import java.util.UUID

public interface PaperTetherPlayerService : ServerTetherPlayerService {

    override fun player(uniqueId: UUID): PaperTetherPlayer?

    override fun player(username: String): PaperTetherPlayer?

    /**
     * Returns the service player represented by the given [paperPlayer].
     */
    public fun player(paperPlayer: Player): PaperTetherPlayer

    override fun players(): Collection<PaperTetherPlayer>
}
