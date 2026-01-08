package net.voxelpi.voxcloud.server.paper.api.player

import net.kyori.adventure.identity.Identified
import net.voxelpi.voxcloud.server.api.player.ServerCloudPlayerService
import org.bukkit.entity.Player
import java.util.UUID

public interface PaperServerCloudPlayerService : ServerCloudPlayerService {

    override fun serverPlayer(uniqueId: UUID): PaperServerPlayer?

    override fun serverPlayer(username: String): PaperServerPlayer?

    override fun serverPlayer(identity: Identified): PaperServerPlayer?

    /**
     * Returns the server player represented by the given [paperPlayer].
     */
    public fun serverPlayer(paperPlayer: Player): PaperServerPlayer

    override fun serverPlayers(): Collection<PaperServerPlayer>
}
