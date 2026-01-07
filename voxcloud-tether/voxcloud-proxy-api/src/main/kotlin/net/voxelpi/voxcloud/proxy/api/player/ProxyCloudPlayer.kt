package net.voxelpi.voxcloud.proxy.api.player

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.player.CloudPlayer
import net.voxelpi.voxcloud.proxy.api.ProxyContext
import net.voxelpi.voxcloud.proxy.api.instance.server.ProxyServer

public interface ProxyCloudPlayer : CloudPlayer {

    /**
     * The proxy the player is currently on.
     */
    public val proxy: ProxyContext

    /**
     * The server the player is currently on.
     */
    public val server: ProxyServer?

    override val proxyId: CloudId
        get() = proxy.id

    override val serverId: CloudId?
        get() = server?.id

    /**
     * The ping of the player in ms.
     */
    public val ping: Long

    /**
     * Sends the player to the given [server].
     */
    public fun sendToServer(server: ProxyServer, silent: Boolean = false)
}
