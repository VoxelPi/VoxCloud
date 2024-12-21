package net.voxelpi.voxcloud.cloud.service.server

import net.voxelpi.voxcloud.cloud.service.CloudServiceConfig
import net.voxelpi.voxcloud.network.api.service.NetworkServiceId

@JvmRecord
data class CloudServerConfig(
    override val serviceId: NetworkServiceId,
    override val platform: CloudServerPlatform,
    override val port: Int,
) : CloudServiceConfig
