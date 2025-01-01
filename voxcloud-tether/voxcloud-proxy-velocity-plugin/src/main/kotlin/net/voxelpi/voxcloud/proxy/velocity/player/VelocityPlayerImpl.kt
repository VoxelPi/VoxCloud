package net.voxelpi.voxcloud.proxy.velocity.player

import com.velocitypowered.api.proxy.Player
import net.voxelpi.voxcloud.proxy.velocity.api.player.VelocityPlayer
import java.util.UUID

class VelocityPlayerImpl(
    val velocityPlayer: Player,
) : VelocityPlayer {

    override val uniqueId: UUID
        get() = velocityPlayer.uniqueId

    override val username: String
        get() = velocityPlayer.username
}
