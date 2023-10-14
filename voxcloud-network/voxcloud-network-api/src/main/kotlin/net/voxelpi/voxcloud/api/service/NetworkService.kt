package net.voxelpi.voxcloud.api.service

interface NetworkService {

    /**
     * The id of the service.
     */
    val serviceId: NetworkServiceId

    /**
     * The group of the service.
     */
    val group: NetworkServiceGroup
}
