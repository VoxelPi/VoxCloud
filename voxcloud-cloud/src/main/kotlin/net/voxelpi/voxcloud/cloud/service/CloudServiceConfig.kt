package net.voxelpi.voxcloud.cloud.service

import net.voxelpi.voxcloud.network.api.NetworkId

interface CloudServiceConfig {
    val serviceId: NetworkId

    val platform: CloudServicePlatform

    val port: Int
}
