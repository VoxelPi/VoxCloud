package net.voxelpi.voxcloud.proxy.player

import net.voxelpi.voxcloud.cloud.player.CloudPlayerImpl
import net.voxelpi.voxcloud.proxy.ProxyTetherImpl
import net.voxelpi.voxcloud.proxy.TetherProxyImpl
import net.voxelpi.voxcloud.proxy.api.player.ProxyCloudPlayer

abstract class ProxyCloudPlayerImpl : ProxyCloudPlayer, CloudPlayerImpl {

    protected abstract val tether: ProxyTetherImpl

    override val proxy: TetherProxyImpl
        get() = tether.instance
}
