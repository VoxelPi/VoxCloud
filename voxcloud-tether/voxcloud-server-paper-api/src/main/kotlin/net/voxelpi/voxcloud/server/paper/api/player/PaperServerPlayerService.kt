package net.voxelpi.voxcloud.server.paper.api.player

import net.voxelpi.voxcloud.server.api.player.ServerPlayerService
import org.bukkit.entity.Player
import java.util.UUID

public interface PaperServerPlayerService : ServerPlayerService {

    override fun player(uniqueId: UUID): PaperServerPlayer?

    override fun player(username: String): PaperServerPlayer?

    /**
     * Returns the service player represented by the given [paperPlayer].
     */
    public fun player(paperPlayer: Player): PaperServerPlayer

    override fun players(): Collection<PaperServerPlayer>
}
