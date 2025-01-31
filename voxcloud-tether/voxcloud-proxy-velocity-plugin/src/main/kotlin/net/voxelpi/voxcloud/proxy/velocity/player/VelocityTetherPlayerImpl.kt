package net.voxelpi.voxcloud.proxy.velocity.player

import com.velocitypowered.api.proxy.Player
import com.velocitypowered.api.proxy.server.RegisteredServer
import net.voxelpi.voxcloud.cloud.api.storage.property.MutableSyncedPropertyMap
import net.voxelpi.voxcloud.proxy.cloud.instance.server.ProxyServerImpl
import net.voxelpi.voxcloud.proxy.player.ProxyTetherPlayerImpl
import net.voxelpi.voxcloud.proxy.velocity.VelocityProxyTetherImpl
import net.voxelpi.voxcloud.proxy.velocity.api.player.VelocityTetherPlayer
import java.util.UUID
import kotlin.jvm.optionals.getOrNull

class VelocityTetherPlayerImpl(
    override val tether: VelocityProxyTetherImpl,
    override val platformPlayer: Player,
    override val properties: MutableSyncedPropertyMap,
) : ProxyTetherPlayerImpl<Player>(), VelocityTetherPlayer {

    override val uniqueId: UUID
        get() = platformPlayer.uniqueId

    override val username: String
        get() = platformPlayer.username

    override val server: ProxyServerImpl<RegisteredServer, Player>?
        get() = platformPlayer.currentServer.getOrNull()?.let { tether.serverAdapterService.adapter(it.server).server }

    fun cleanup() {
        properties.cleanup()
    }
}
