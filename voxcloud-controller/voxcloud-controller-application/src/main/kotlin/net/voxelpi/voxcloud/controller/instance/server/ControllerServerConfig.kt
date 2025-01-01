package net.voxelpi.voxcloud.controller.instance.server

import net.voxelpi.voxcloud.cloud.api.NetworkId
import net.voxelpi.voxcloud.controller.instance.ControllerInstanceConfig

@JvmRecord
data class ControllerServerConfig(
    override val serviceId: NetworkId,
    override val platform: ControllerServerPlatform,
    override val port: Int,
) : ControllerInstanceConfig
