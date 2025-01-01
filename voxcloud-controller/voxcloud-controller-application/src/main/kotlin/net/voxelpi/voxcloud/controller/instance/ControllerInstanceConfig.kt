package net.voxelpi.voxcloud.controller.instance

import net.voxelpi.voxcloud.cloud.api.NetworkId

interface ControllerInstanceConfig {
    val serviceId: NetworkId

    val platform: ControllerInstancePlatform

    val port: Int
}
