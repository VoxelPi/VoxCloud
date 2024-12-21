package net.voxelpi.voxcloud.cloud.service

import net.voxelpi.voxcloud.network.api.service.NetworkServiceId

interface CloudServiceConfig {
    val serviceId: NetworkServiceId

    val platform: CloudServicePlatform

    val port: Int
}
