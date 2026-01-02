package net.voxelpi.voxcloud.proxy

import kotlinx.coroutines.runBlocking
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.monitor.CloudEntitySubscription
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.instance.proxy.CloudProxyImpl
import net.voxelpi.voxcloud.proxy.api.TetherProxy
import net.voxelpi.voxcloud.proxy.instance.ProxyInstanceImpl
import net.voxelpi.voxcloud.tether.TetherInstanceImpl

class TetherProxyImpl(
    id: CloudId,
    override val entity: CloudEntitySubscription,
    override val platform: InstancePlatform.Proxy,
) : TetherInstanceImpl(id), CloudProxyImpl, ProxyInstanceImpl, TetherProxy {

    init {
        runBlocking {}
    }

    fun cleanup() {
        entity.close()
    }
}
