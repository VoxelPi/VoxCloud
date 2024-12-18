package net.voxelpi.voxcloud.network.api.service

interface NetworkService {

    /**
     * The id of the service.
     */
    val serviceId: NetworkServiceId

    /**
     * The group of the service.
     */
    val template: NetworkServiceGroup
}
