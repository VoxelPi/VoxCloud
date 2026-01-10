package net.voxelpi.voxcloud.proxy

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.instance.proxy.AbstractCloudProxyImpl
import net.voxelpi.voxcloud.proxy.api.ProxyContext
import net.voxelpi.voxcloud.proxy.instance.ProxyInstanceImpl
import net.voxelpi.voxcloud.proxy.instance.ProxyInstanceServiceImpl
import net.voxelpi.voxcloud.proxy.player.AbstractProxyPlayerServiceImpl
import net.voxelpi.voxcloud.proxy.player.ProxyPlayerQueueService

abstract class AbstractProxyContextImpl(
    open val tether: ProxyTetherImpl,
    override val platform: InstancePlatform.Proxy,
) : ProxyContext, AbstractCloudProxyImpl, ProxyInstanceImpl {

    override val id: CloudId
        get() = tether.id

    abstract override val playerService: AbstractProxyPlayerServiceImpl

    abstract override val instanceService: ProxyInstanceServiceImpl

    abstract val joinQueueService: ProxyPlayerQueueService

    open fun cleanup() {}
}
