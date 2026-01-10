package net.voxelpi.voxcloud.server.paper.api.player

import net.voxelpi.voxcloud.server.api.player.ServerPlayer
import net.voxelpi.voxcloud.server.paper.api.PaperServerContext
import org.bukkit.entity.Player

public interface PaperServerPlayer : ServerPlayer {

    public val paperPlayer: Player

    override val server: PaperServerContext
}
