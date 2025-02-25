package net.voxelpi.voxcloud.proxy.api.instance.server

import net.voxelpi.voxcloud.proxy.api.player.ProxyCloudPlayer

public interface ProxyServerAdapter {

    /**
     * The [ProxyServer] to which the adapter belongs.
     */
    public val server: ProxyServer

    /**
     * Returns all players that are currently on the server.
     */
    public fun players(): Collection<ProxyCloudPlayer>
}
