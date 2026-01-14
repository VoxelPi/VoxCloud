package net.voxelpi.voxcloud.proxy.instance.server

import net.voxelpi.voxcloud.cloud.api.entity.CloudEntitySubscription
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.server.ServerProperties
import net.voxelpi.voxcloud.cloud.instance.server.AbstractCloudServerImpl
import net.voxelpi.voxcloud.proxy.api.instance.server.ProxyServer
import net.voxelpi.voxcloud.proxy.instance.ProxyInstanceImpl

abstract class AbstractProxyServerImpl(
    override val entity: CloudEntitySubscription,
) : AbstractCloudServerImpl, ProxyServer, ProxyInstanceImpl {

    override val platform: InstancePlatform.Server
        get() = properties[ServerProperties.PLATFORM]!!

    abstract val port: Int
}
