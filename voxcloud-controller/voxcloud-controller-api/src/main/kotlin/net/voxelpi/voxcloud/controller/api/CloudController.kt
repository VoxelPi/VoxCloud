package net.voxelpi.voxcloud.controller.api

import net.voxelpi.voxcloud.cloud.api.CloudNode
import net.voxelpi.voxcloud.controller.api.instance.ControllerInstanceService

public interface CloudController : CloudNode {

    override val instanceService: ControllerInstanceService
}
