package net.voxelpi.voxcloud.proxy.velocity.api.player

import com.velocitypowered.api.proxy.Player
import net.voxelpi.voxcloud.proxy.api.player.ProxyPlayerService

public interface VelocityProxyPlayerService<P : VelocityProxyPlayer> : ProxyPlayerService<P> {

    /**
     * Returns the service player represented by the given [velocityPlayer].
     */
    public fun player(velocityPlayer: Player): P
}
