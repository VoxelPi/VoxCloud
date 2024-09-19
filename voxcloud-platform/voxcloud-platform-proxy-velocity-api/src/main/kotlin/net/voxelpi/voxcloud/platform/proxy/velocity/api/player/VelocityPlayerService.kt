package net.voxelpi.voxcloud.platform.proxy.velocity.api.player

import com.velocitypowered.api.proxy.Player
import net.voxelpi.voxcloud.platform.proxy.api.player.ProxyPlayerService
import java.util.UUID

interface VelocityPlayerService : ProxyPlayerService {

    override fun player(uniqueId: UUID): VelocityPlayer?

    override fun player(username: String): VelocityPlayer?

    /**
     * Returns the service player represented by the given [velocityPlayer].
     */
    fun player(velocityPlayer: Player): VelocityPlayer
}
