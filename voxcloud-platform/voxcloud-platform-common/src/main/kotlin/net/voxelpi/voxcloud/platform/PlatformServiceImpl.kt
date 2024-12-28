package net.voxelpi.voxcloud.platform

import net.voxelpi.voxcloud.network.api.NetworkId
import net.voxelpi.voxcloud.platform.api.PlatformService

abstract class PlatformServiceImpl : PlatformService {

    override val serviceId: NetworkId = NetworkId.fromQualifier(System.getenv("voxcloud_service_qualifier"))
}
