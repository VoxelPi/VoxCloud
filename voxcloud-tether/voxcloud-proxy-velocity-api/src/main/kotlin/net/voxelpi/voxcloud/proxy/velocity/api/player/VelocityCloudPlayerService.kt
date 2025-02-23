package net.voxelpi.voxcloud.proxy.velocity.api.player

import com.velocitypowered.api.proxy.Player
import net.voxelpi.voxcloud.proxy.api.player.ProxyCloudPlayerService
import java.util.UUID

public interface VelocityCloudPlayerService : ProxyCloudPlayerService {

    override fun player(uniqueId: UUID): VelocityCloudPlayer?

    override fun player(username: String): VelocityCloudPlayer?

    /**
     * Returns the service player represented by the given [velocityPlayer].
     */
    public fun player(velocityPlayer: Player): VelocityCloudPlayer

    override fun players(): Collection<VelocityCloudPlayer>
}
