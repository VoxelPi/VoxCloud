package net.voxelpi.voxcloud.proxy.api

import net.voxelpi.voxcloud.cloud.api.instance.proxy.CloudProxy
import net.voxelpi.voxcloud.proxy.api.instance.ProxyInstanceService
import net.voxelpi.voxcloud.proxy.api.instance.server.ProxyServerAdapterService
import net.voxelpi.voxcloud.proxy.api.player.ProxyCloudPlayerService
import net.voxelpi.voxcloud.tether.api.InstanceContext

public interface ProxyContext : InstanceContext, CloudProxy {

    public val playerService: ProxyCloudPlayerService

    public val instanceService: ProxyInstanceService

    public val serverAdapterService: ProxyServerAdapterService
}
