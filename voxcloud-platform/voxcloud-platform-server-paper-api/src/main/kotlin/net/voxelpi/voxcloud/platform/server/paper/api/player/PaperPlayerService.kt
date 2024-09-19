package net.voxelpi.voxcloud.platform.server.paper.api.player

import net.voxelpi.voxcloud.platform.server.api.player.ServerPlayerService
import org.bukkit.entity.Player
import java.util.UUID

interface PaperPlayerService : ServerPlayerService {

    override fun player(uniqueId: UUID): PaperPlayer?

    override fun player(username: String): PaperPlayer?

    /**
     * Returns the service player represented by the given [paperPlayer].
     */
    fun player(paperPlayer: Player): PaperPlayer
}
