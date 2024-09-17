package net.voxelpi.voxcloud.platform.proxy.velocity.api.player

import com.velocitypowered.api.proxy.Player
import net.voxelpi.voxcloud.platform.proxy.api.player.ProxyPlayerService

interface VelocityPlayerService : ProxyPlayerService {

    /**
     * Returns the service player represented by the given [velocityPlayer].
     */
    fun player(velocityPlayer: Player): VelocityPlayer
}
