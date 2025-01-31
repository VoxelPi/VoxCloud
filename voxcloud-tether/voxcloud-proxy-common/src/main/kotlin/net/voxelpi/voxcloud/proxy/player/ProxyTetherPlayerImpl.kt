package net.voxelpi.voxcloud.proxy.player

import net.voxelpi.voxcloud.proxy.ProxyTetherImpl
import net.voxelpi.voxcloud.proxy.TetherProxyImpl
import net.voxelpi.voxcloud.proxy.api.player.ProxyTetherPlayer
import net.voxelpi.voxcloud.proxy.cloud.player.ProxyPlayerImpl

abstract class ProxyTetherPlayerImpl<P : Any> : ProxyTetherPlayer<P>, ProxyPlayerImpl {

    protected abstract val tether: ProxyTetherImpl

    override val proxy: TetherProxyImpl
        get() = tether.instance
}
