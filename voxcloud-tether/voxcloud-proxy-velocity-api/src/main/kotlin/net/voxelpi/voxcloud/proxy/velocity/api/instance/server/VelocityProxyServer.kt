package net.voxelpi.voxcloud.proxy.velocity.api.instance.server

import com.velocitypowered.api.proxy.server.RegisteredServer
import net.voxelpi.voxcloud.proxy.api.instance.server.ProxyServer
import net.voxelpi.voxcloud.proxy.velocity.api.instance.VelocityProxyInstance
import net.voxelpi.voxcloud.proxy.velocity.api.player.VelocityProxyPlayer

public interface VelocityProxyServer : ProxyServer, VelocityProxyInstance {

    public val velocityServer: RegisteredServer

    override fun players(): Collection<VelocityProxyPlayer>
}
