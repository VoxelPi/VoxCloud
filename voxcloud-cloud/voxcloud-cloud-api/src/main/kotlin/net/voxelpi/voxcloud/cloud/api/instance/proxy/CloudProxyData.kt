package net.voxelpi.voxcloud.cloud.api.instance.proxy

import net.voxelpi.voxcloud.cloud.api.instance.CloudInstanceData
import java.util.UUID

public interface CloudProxyData : CloudInstanceData {

    /**
     * The unique ids of all players that are currently on the proxy.
     */
    public val players: Collection<UUID>
}
