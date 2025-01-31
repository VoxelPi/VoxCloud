package net.voxelpi.voxcloud.proxy.velocity.server

import com.velocitypowered.api.proxy.Player
import com.velocitypowered.api.proxy.server.RegisteredServer
import net.voxelpi.voxcloud.proxy.cloud.instance.server.ProxyServerImpl
import net.voxelpi.voxcloud.proxy.velocity.VelocityProxyTetherImpl
import net.voxelpi.voxcloud.proxy.velocity.api.player.VelocityTetherPlayer
import net.voxelpi.voxcloud.proxy.velocity.api.server.VelocityServerAdapter

class VelocityServerAdapterImpl(
    private val tether: VelocityProxyTetherImpl,
    override val server: ProxyServerImpl<RegisteredServer, Player>,
    override val platformServer: RegisteredServer,
) : VelocityServerAdapter {

    init {
        server.registerAdapter(this)
    }

    override fun players(): Collection<VelocityTetherPlayer> {
        return platformServer.playersConnected.map(tether.tetherPlayerService::player)
    }

    fun cleanup() {
        server.unregisterAdapter()
    }
}
