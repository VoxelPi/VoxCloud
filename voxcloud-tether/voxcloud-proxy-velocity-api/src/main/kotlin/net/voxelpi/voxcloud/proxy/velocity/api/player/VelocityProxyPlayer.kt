package net.voxelpi.voxcloud.proxy.velocity.api.player

import net.voxelpi.voxcloud.proxy.api.player.ProxyPlayer
import net.voxelpi.voxcloud.proxy.velocity.api.VelocityProxyContext
import net.voxelpi.voxcloud.proxy.velocity.api.instance.server.VelocityProxyServer

public interface VelocityProxyPlayer : ProxyPlayer {

    override val proxy: VelocityProxyContext

    override val server: VelocityProxyServer?
}
