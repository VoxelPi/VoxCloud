package net.voxelpi.voxcloud.platform.server.paper.player

import net.voxelpi.voxcloud.platform.server.paper.api.player.PaperPlayer
import org.bukkit.entity.Player
import java.util.UUID

class PaperPlayerImpl(
    val paperPlayer: Player,
) : PaperPlayer {

    override val uniqueId: UUID
        get() = paperPlayer.uniqueId

    override val username: String
        get() = paperPlayer.name
}
