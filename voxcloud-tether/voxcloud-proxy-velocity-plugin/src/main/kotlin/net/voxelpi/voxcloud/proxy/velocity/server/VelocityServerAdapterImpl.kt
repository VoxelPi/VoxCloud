package net.voxelpi.voxcloud.proxy.velocity.server

import com.velocitypowered.api.proxy.server.RegisteredServer
import net.voxelpi.voxcloud.proxy.instance.server.ProxyServerImpl
import net.voxelpi.voxcloud.proxy.velocity.VelocityProxyTetherImpl
import net.voxelpi.voxcloud.proxy.velocity.api.player.VelocityCloudPlayer
import net.voxelpi.voxcloud.proxy.velocity.api.server.VelocityServerAdapter

class VelocityServerAdapterImpl(
    private val tether: VelocityProxyTetherImpl,
    override val server: ProxyServerImpl,
    val platformServer: RegisteredServer,
) : VelocityServerAdapter {

    init {
        server.registerAdapter(this)
    }

    override fun players(): Collection<VelocityCloudPlayer> {
        return platformServer.playersConnected.map(tether.proxy.playerService::player)
    }

    fun cleanup() {
        server.unregisterAdapter()
    }
}
