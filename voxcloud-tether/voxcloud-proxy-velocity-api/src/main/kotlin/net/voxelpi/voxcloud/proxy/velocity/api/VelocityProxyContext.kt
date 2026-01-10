package net.voxelpi.voxcloud.proxy.velocity.api

import net.voxelpi.voxcloud.proxy.api.ProxyContext
import net.voxelpi.voxcloud.proxy.velocity.api.player.VelocityProxyPlayerService
import net.voxelpi.voxcloud.proxy.velocity.api.server.VelocityServerAdapterService

public interface VelocityProxyContext : ProxyContext {

    override val playerService: VelocityProxyPlayerService

    override val serverAdapterService: VelocityServerAdapterService
}
