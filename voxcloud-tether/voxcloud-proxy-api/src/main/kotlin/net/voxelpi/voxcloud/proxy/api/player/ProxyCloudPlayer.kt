package net.voxelpi.voxcloud.proxy.api.player

import net.voxelpi.voxcloud.cloud.api.player.CloudPlayer
import net.voxelpi.voxcloud.proxy.api.instance.server.ProxyServer

public interface ProxyCloudPlayer : CloudPlayer {

    /**
     * Sends the player to the given [server].
     */
    public fun sendToServer(server: ProxyServer)
}
