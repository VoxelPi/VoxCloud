package net.voxelpi.voxcloud.proxy.velocity.api.player

import net.voxelpi.voxcloud.proxy.api.player.ProxyPlayer
import net.voxelpi.voxcloud.proxy.velocity.api.VelocityProxyContext

public interface VelocityProxyPlayer : ProxyPlayer {

    override val proxy: VelocityProxyContext
}
