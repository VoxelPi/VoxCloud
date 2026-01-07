package net.voxelpi.voxcloud.proxy.player

import net.voxelpi.voxcloud.cloud.player.AbstractCloudPlayerImpl
import net.voxelpi.voxcloud.proxy.AbstractProxyContextImpl
import net.voxelpi.voxcloud.proxy.ProxyTetherImpl
import net.voxelpi.voxcloud.proxy.api.player.ProxyCloudPlayer

abstract class ProxyCloudPlayerImpl : ProxyCloudPlayer, AbstractCloudPlayerImpl {

    protected abstract val tether: ProxyTetherImpl

    override val proxy: AbstractProxyContextImpl
        get() = tether.proxy
}
