package net.voxelpi.voxcloud.proxy.api.instance.server

import net.voxelpi.voxcloud.cloud.api.instance.server.CloudServer
import net.voxelpi.voxcloud.proxy.api.instance.ProxyInstance
import net.voxelpi.voxcloud.proxy.api.player.ProxyCloudPlayer

public interface ProxyServer : ProxyInstance, CloudServer {

    public val adapter: ProxyServerAdapter?

    public fun players(): Collection<ProxyCloudPlayer>
}
