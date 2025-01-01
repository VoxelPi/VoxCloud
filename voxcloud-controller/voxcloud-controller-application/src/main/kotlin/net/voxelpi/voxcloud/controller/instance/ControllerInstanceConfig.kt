package net.voxelpi.voxcloud.controller.instance

import net.voxelpi.voxcloud.cloud.api.CloudId

interface ControllerInstanceConfig {
    val serviceId: CloudId

    val platform: ControllerInstancePlatform

    val port: Int
}
