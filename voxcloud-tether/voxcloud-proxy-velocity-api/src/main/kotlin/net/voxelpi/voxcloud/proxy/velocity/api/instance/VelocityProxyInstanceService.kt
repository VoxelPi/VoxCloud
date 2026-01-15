package net.voxelpi.voxcloud.proxy.velocity.api.instance

import com.velocitypowered.api.proxy.server.RegisteredServer
import net.voxelpi.voxcloud.proxy.api.instance.ProxyInstanceService
import net.voxelpi.voxcloud.proxy.velocity.api.VelocityProxyContext
import net.voxelpi.voxcloud.proxy.velocity.api.instance.server.VelocityProxyServer

public interface VelocityProxyInstanceService<out I : VelocityProxyInstance, out S : VelocityProxyServer, out P : VelocityProxyContext> : ProxyInstanceService<I, S, P> {

    public fun server(registeredServer: RegisteredServer): S
}
