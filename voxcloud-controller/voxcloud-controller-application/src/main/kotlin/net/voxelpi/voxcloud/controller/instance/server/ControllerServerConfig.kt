package net.voxelpi.voxcloud.controller.instance.server

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.controller.instance.ControllerInstanceConfig

@JvmRecord
data class ControllerServerConfig(
    override val serviceId: CloudId,
    override val platform: ControllerServerPlatform,
    override val port: Int,
) : ControllerInstanceConfig
