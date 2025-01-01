package net.voxelpi.voxcloud.cloud.api.instance

import net.voxelpi.voxcloud.cloud.api.NetworkId

interface CloudInstance {

    /**
     * The id of the service.
     */
    val serviceId: NetworkId
}
