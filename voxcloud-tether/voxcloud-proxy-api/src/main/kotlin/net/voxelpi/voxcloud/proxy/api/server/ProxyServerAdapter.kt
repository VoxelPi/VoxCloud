package net.voxelpi.voxcloud.proxy.api.server

import net.voxelpi.voxcloud.proxy.api.cloud.instance.server.ProxyServer
import net.voxelpi.voxcloud.proxy.api.player.ProxyTetherPlayer

public interface ProxyServerAdapter {

    /**
     * The [ProxyServer] to which the adapter belongs.
     */
    public val server: ProxyServer

    /**
     * Returns all players that are currently on the server.
     */
    public fun players(): Collection<ProxyTetherPlayer>
}
