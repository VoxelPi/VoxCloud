package net.voxelpi.voxcloud.platform.server.paper.api.player

import net.voxelpi.voxcloud.platform.server.api.player.ServerPlayerService
import org.bukkit.entity.Player

interface PaperPlayerService : ServerPlayerService {

    /**
     * Returns the service player represented by the given [paperPlayer].
     */
    fun player(paperPlayer: Player): PaperPlayer
}
