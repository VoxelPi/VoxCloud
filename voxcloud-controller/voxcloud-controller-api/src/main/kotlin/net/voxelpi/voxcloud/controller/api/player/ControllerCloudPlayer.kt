package net.voxelpi.voxcloud.controller.api.player

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.player.CloudPlayer
import net.voxelpi.voxcloud.controller.api.instance.proxy.ControllerProxy
import net.voxelpi.voxcloud.controller.api.instance.server.ControllerServer

public interface ControllerCloudPlayer : CloudPlayer {

    /**
     * The proxy the player is currently on.
     */
    public val proxy: ControllerProxy

    /**
     * The server the player is currently on.
     */
    public val server: ControllerServer?

    override val proxyId: CloudId
        get() = proxy.id

    override val serverId: CloudId?
        get() = server?.id
}
