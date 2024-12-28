package net.voxelpi.voxcloud.platform.proxy.velocity

import com.velocitypowered.api.proxy.ProxyServer
import net.voxelpi.platform.proxy.PlatformProxyImpl
import net.voxelpi.voxcloud.platform.proxy.velocity.api.VelocityPlatformProxy

class VelocityPlatformProxyImpl(
    private val proxy: ProxyServer,
) : PlatformProxyImpl(), VelocityPlatformProxy
