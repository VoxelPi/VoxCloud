package net.voxelpi.voxcloud.cloud.api.instance.server

import net.voxelpi.voxcloud.cloud.api.instance.CloudInstanceData
import java.util.UUID

public interface CloudServerData : CloudInstanceData {

    /**
     * The unique ids of all players that are currently on the server.
     */
    public val players: Collection<UUID>

    /**
     * If the server is persistent.
     */
    public val persistent: Boolean
}
