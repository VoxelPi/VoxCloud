package net.voxelpi.voxcloud.proxy.velocity.api.player

import com.velocitypowered.api.proxy.Player
import net.voxelpi.voxcloud.proxy.api.player.ProxyPlayerService
import java.util.UUID

public interface VelocityPlayerService : ProxyPlayerService {

    override fun player(uniqueId: UUID): VelocityPlayer?

    override fun player(username: String): VelocityPlayer?

    /**
     * Returns the service player represented by the given [velocityPlayer].
     */
    public fun player(velocityPlayer: Player): VelocityPlayer

    override fun players(): Collection<VelocityPlayer>
}
