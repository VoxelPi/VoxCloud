package net.voxelpi.voxcloud.proxy.api.instance.server

import net.voxelpi.voxcloud.cloud.api.instance.server.CloudServer
import net.voxelpi.voxcloud.proxy.api.instance.ProxyInstance
import net.voxelpi.voxcloud.proxy.api.player.ProxyPlayer

public interface ProxyServer : ProxyInstance, CloudServer {

    public val adapter: ProxyServerAdapter?

    public fun players(): Collection<ProxyPlayer>
}
