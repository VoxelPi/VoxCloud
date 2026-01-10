package net.voxelpi.voxcloud.server.api.player

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.player.CloudPlayer
import net.voxelpi.voxcloud.server.api.ServerContext

public interface ServerPlayer : CloudPlayer {

    /**
     * The server the player is currently on (this server).
     */
    public val server: ServerContext

    override val serverId: CloudId?
        get() = server.id
}
