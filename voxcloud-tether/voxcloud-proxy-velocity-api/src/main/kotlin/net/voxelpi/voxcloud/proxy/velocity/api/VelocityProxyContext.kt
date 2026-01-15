package net.voxelpi.voxcloud.proxy.velocity.api

import net.voxelpi.voxcloud.proxy.api.ProxyContext
import net.voxelpi.voxcloud.proxy.velocity.api.instance.VelocityProxyInstance
import net.voxelpi.voxcloud.proxy.velocity.api.instance.VelocityProxyInstanceService
import net.voxelpi.voxcloud.proxy.velocity.api.player.VelocityProxyPlayerService

public interface VelocityProxyContext : ProxyContext, VelocityProxyInstance {

    override val playerService: VelocityProxyPlayerService

    override val instanceService: VelocityProxyInstanceService<*, *, *>
}
