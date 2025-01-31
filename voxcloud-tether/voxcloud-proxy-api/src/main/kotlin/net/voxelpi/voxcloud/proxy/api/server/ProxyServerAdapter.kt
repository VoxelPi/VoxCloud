package net.voxelpi.voxcloud.proxy.api.server

import net.voxelpi.voxcloud.proxy.api.cloud.instance.server.ProxyServer
import net.voxelpi.voxcloud.proxy.api.player.ProxyTetherPlayer

public interface ProxyServerAdapter<S : Any, P : Any> {

    /**
     * The [ProxyServer] to which the adapter belongs.
     */
    public val server: ProxyServer<S, P>

    /**
     * The platform server of the adapter.
     */
    public val platformServer: S

    /**
     * Returns all players that are currently on the server.
     */
    public fun players(): Collection<ProxyTetherPlayer<P>>
}
