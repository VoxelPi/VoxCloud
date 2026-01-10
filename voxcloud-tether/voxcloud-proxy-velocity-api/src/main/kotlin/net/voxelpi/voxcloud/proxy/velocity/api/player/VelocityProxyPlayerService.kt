package net.voxelpi.voxcloud.proxy.velocity.api.player

import com.velocitypowered.api.proxy.Player
import net.voxelpi.voxcloud.proxy.api.player.ProxyPlayerService
import java.util.UUID

public interface VelocityProxyPlayerService : ProxyPlayerService {

    override fun player(uniqueId: UUID): VelocityProxyPlayer?

    override fun player(username: String): VelocityProxyPlayer?

    /**
     * Returns the service player represented by the given [velocityPlayer].
     */
    public fun player(velocityPlayer: Player): VelocityProxyPlayer

    override fun players(): Collection<VelocityProxyPlayer>
}
