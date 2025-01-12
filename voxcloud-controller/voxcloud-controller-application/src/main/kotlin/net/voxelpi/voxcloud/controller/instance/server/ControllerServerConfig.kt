package net.voxelpi.voxcloud.controller.instance.server

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.controller.instance.ControllerInstanceConfig

@JvmRecord
data class ControllerServerConfig(
    override val id: CloudId,
    override val platform: InstancePlatform.Server,
    override val port: Int,
) : ControllerInstanceConfig
