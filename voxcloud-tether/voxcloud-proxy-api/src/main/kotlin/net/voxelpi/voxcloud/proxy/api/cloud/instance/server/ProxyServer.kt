package net.voxelpi.voxcloud.proxy.api.cloud.instance.server

import net.voxelpi.voxcloud.cloud.api.instance.server.CloudServer
import net.voxelpi.voxcloud.proxy.api.cloud.instance.ProxyInstance
import net.voxelpi.voxcloud.proxy.api.player.ProxyTetherPlayer
import net.voxelpi.voxcloud.proxy.api.server.ProxyServerAdapter

public interface ProxyServer<S : Any, P : Any> : ProxyInstance, CloudServer {

    public val adapter: ProxyServerAdapter<S, P>?

    public fun players(): Collection<ProxyTetherPlayer<P>>
}
