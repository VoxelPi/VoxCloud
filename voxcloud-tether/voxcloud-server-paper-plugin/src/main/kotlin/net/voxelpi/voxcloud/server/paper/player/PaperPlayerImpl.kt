package net.voxelpi.voxcloud.server.paper.player

import net.voxelpi.voxcloud.cloud.api.instance.proxy.CloudProxy
import net.voxelpi.voxcloud.cloud.api.instance.server.CloudServer
import net.voxelpi.voxcloud.server.paper.api.player.PaperPlayer
import org.bukkit.entity.Player
import java.util.UUID

class PaperPlayerImpl(
    val paperPlayer: Player,
) : PaperPlayer {

    override val uniqueId: UUID
        get() = paperPlayer.uniqueId

    override val username: String
        get() = paperPlayer.name

    override val proxy: CloudProxy
        get() = TODO("Not yet implemented")

    override val server: CloudServer
        get() = TODO("Not yet implemented")
}
