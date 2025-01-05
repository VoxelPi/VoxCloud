package net.voxelpi.voxcloud.cloud.api.player.data

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.user.data.CloudUserData

/**
 * The data of a cloud player.
 */
public interface CloudPlayerData : CloudUserData {

    /**
     * The id of the server the player is currently connected to.
     * This can be null if the player has not been connected to a server.
     */
    public val server: CloudId?

    /**
     * The id of the proxy the player is currently connected to.
     */
    public val proxy: CloudId
}
