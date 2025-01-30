package net.voxelpi.voxcloud.proxy

import net.voxelpi.voxcloud.proxy.api.ProxyTether
import net.voxelpi.voxcloud.proxy.cloud.instance.ProxyInstanceServiceImpl
import net.voxelpi.voxcloud.tether.TetherImpl

abstract class ProxyTetherImpl : ProxyTether, TetherImpl() {

    abstract override val instance: TetherProxyImpl

    abstract override val instanceService: ProxyInstanceServiceImpl<*, *>
}
