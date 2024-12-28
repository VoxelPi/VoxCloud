package net.voxelpi.voxcloud.network.api.service

import net.voxelpi.voxcloud.network.api.NetworkId

interface NetworkService {

    /**
     * The id of the service.
     */
    val serviceId: NetworkId
}
