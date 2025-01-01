package net.voxelpi.voxcloud.proxy.velocity

import com.velocitypowered.api.proxy.ProxyServer
import net.voxelpi.voxcloud.proxy.SelfProxyImpl
import net.voxelpi.voxcloud.proxy.velocity.api.VelocitySelfProxy

class VelocitySelfProxyImpl(
    private val proxy: ProxyServer,
) : SelfProxyImpl(), VelocitySelfProxy
