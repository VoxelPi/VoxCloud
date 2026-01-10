package net.voxelpi.voxcloud.server.paper.api.player

import net.kyori.adventure.identity.Identified
import net.voxelpi.voxcloud.server.api.player.ServerPlayerService
import org.bukkit.entity.Player
import java.util.UUID

public interface PaperServerPlayerService : ServerPlayerService {

    override fun player(uniqueId: UUID): PaperServerPlayer?

    override fun player(username: String): PaperServerPlayer?

    override fun player(identity: Identified): PaperServerPlayer?

    /**
     * Returns the server player corresponding to the given [paperPlayer].
     */
    public fun player(paperPlayer: Player): PaperServerPlayer

    override fun players(): Collection<PaperServerPlayer>
}
