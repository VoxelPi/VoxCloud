package net.voxelpi.voxcloud.cloud.api.instance

import net.voxelpi.voxcloud.cloud.api.NetworkId

public interface CloudInstance {

    /**
     * The id of the service.
     */
    public val serviceId: NetworkId
}
