package net.voxelpi.voxcloud.platform.proxy.velocity.player

import com.velocitypowered.api.proxy.Player
import com.velocitypowered.api.proxy.ProxyServer
import net.voxelpi.voxcloud.platform.proxy.velocity.api.player.VelocityPlayer
import net.voxelpi.voxcloud.platform.proxy.velocity.api.player.VelocityPlayerService
import java.util.UUID
import kotlin.jvm.optionals.getOrElse

class VelocityPlayerServiceImpl(
    private val proxy: ProxyServer,
) : VelocityPlayerService {

    override fun player(uniqueId: UUID): VelocityPlayer? {
        val velocityPlayer = proxy.getPlayer(uniqueId).getOrElse { return null }
        return VelocityPlayerImpl(velocityPlayer)
    }

    override fun player(username: String): VelocityPlayer? {
        val velocityPlayer = proxy.getPlayer(username).getOrElse { return null }
        return VelocityPlayerImpl(velocityPlayer)
    }

    override fun player(velocityPlayer: Player): VelocityPlayer {
        return VelocityPlayerImpl(velocityPlayer)
    }
}
