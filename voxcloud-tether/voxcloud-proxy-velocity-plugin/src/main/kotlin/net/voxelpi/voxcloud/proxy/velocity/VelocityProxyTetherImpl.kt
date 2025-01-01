package net.voxelpi.voxcloud.proxy.velocity

import net.voxelpi.voxcloud.cloud.api.instance.proxy.CloudProxy
import net.voxelpi.voxcloud.proxy.ProxyTetherImpl
import net.voxelpi.voxcloud.proxy.velocity.api.VelocityProxyTether
import net.voxelpi.voxcloud.proxy.velocity.api.player.VelocityPlayerService

class VelocityProxyTetherImpl : ProxyTetherImpl(), VelocityProxyTether {

    override val instance: CloudProxy
        get() = TODO("Not yet implemented")

    override val instancePlayerService: VelocityPlayerService
        get() = TODO("Not yet implemented")
}
