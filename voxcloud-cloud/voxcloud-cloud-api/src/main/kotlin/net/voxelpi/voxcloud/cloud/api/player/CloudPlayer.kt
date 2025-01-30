package net.voxelpi.voxcloud.cloud.api.player

import net.voxelpi.voxcloud.cloud.api.instance.proxy.CloudProxy
import net.voxelpi.voxcloud.cloud.api.instance.server.CloudServer
import net.voxelpi.voxcloud.cloud.api.user.CloudUser

public interface CloudPlayer : CloudUser {

    /**
     * The proxy the player is currently on.
     */
    public val proxy: CloudProxy

    /**
     * The server the player is currently on.
     */
    public val server: CloudServer?
}
