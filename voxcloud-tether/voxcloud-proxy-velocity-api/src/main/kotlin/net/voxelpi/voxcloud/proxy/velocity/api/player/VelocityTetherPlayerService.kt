package net.voxelpi.voxcloud.proxy.velocity.api.player

import com.velocitypowered.api.proxy.Player
import net.voxelpi.voxcloud.proxy.api.player.ProxyTetherPlayerService
import java.util.UUID

public interface VelocityTetherPlayerService : ProxyTetherPlayerService<Player> {

    override fun player(uniqueId: UUID): VelocityTetherPlayer?

    override fun player(username: String): VelocityTetherPlayer?

    /**
     * Returns the service player represented by the given [velocityPlayer].
     */
    public fun player(velocityPlayer: Player): VelocityTetherPlayer

    override fun players(): Collection<VelocityTetherPlayer>
}
