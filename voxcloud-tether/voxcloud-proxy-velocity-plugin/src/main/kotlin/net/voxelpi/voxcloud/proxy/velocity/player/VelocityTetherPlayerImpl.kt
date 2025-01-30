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
    val velocityPlayer: Player,
    override val properties: MutableSyncedPropertyMap,
) : ProxyTetherPlayerImpl(), VelocityTetherPlayer {

    override val uniqueId: UUID
        get() = velocityPlayer.uniqueId

    override val username: String
        get() = velocityPlayer.username

    override val server: ProxyServerImpl<RegisteredServer, VelocityTetherPlayerImpl>?
        get() = velocityPlayer.currentServer.getOrNull()?.let { tether.serverAdapterService.adapter(it.server).server }

    fun cleanup() {
        properties.cleanup()
    }
}
