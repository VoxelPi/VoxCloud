package net.voxelpi.voxcloud.proxy.player

import net.voxelpi.voxcloud.cloud.player.AbstractCloudPlayerImpl
import net.voxelpi.voxcloud.proxy.ProxyTetherImpl
import net.voxelpi.voxcloud.proxy.api.player.ProxyPlayer

abstract class AbstractProxyPlayerImpl : ProxyPlayer, AbstractCloudPlayerImpl {

    protected abstract val tether: ProxyTetherImpl
}
