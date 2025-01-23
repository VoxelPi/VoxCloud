package net.voxelpi.voxcloud.server.paper.api.player

import net.voxelpi.voxcloud.server.api.player.ServerPlayerService
import org.bukkit.entity.Player
import java.util.UUID

public interface PaperPlayerService : ServerPlayerService {

    override fun player(uniqueId: UUID): PaperPlayer?

    override fun player(username: String): PaperPlayer?

    /**
     * Returns the service player represented by the given [paperPlayer].
     */
    public fun player(paperPlayer: Player): PaperPlayer

    override fun players(): Collection<PaperPlayer>
}
