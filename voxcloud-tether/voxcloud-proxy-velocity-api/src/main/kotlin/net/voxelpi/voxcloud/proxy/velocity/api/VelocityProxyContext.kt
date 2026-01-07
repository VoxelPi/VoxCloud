package net.voxelpi.voxcloud.proxy.velocity.api

import net.voxelpi.voxcloud.proxy.api.ProxyContext
import net.voxelpi.voxcloud.proxy.velocity.api.player.VelocityCloudPlayerService
import net.voxelpi.voxcloud.proxy.velocity.api.server.VelocityServerAdapterService

public interface VelocityProxyContext : ProxyContext {

    override val playerService: VelocityCloudPlayerService

    override val serverAdapterService: VelocityServerAdapterService
}
