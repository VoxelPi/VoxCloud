package net.voxelpi.voxcloud.proxy.velocity.instance.server

import com.velocitypowered.api.proxy.server.RegisteredServer
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntitySubscription
import net.voxelpi.voxcloud.proxy.instance.server.AbstractProxyServerImpl
import net.voxelpi.voxcloud.proxy.velocity.VelocityProxyContextImpl
import net.voxelpi.voxcloud.proxy.velocity.api.instance.server.VelocityProxyServer
import net.voxelpi.voxcloud.proxy.velocity.api.player.VelocityProxyPlayer
import net.voxelpi.voxcloud.proxy.velocity.instance.VelocityProxyInstanceImpl

class VelocityProxyServerImpl(
    private val proxy: VelocityProxyContextImpl,
    entity: CloudEntitySubscription,
    override val velocityServer: RegisteredServer,
) : AbstractProxyServerImpl(entity), VelocityProxyInstanceImpl, VelocityProxyServer {

    override val port: Int
        get() = velocityServer.serverInfo.address.port

    override fun players(): Collection<VelocityProxyPlayer> {
        return velocityServer.playersConnected.map(proxy.playerService::player)
    }
}
