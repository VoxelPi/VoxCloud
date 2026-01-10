package net.voxelpi.voxcloud.controller.api

import net.voxelpi.voxcloud.cloud.api.NodeAccess
import net.voxelpi.voxcloud.controller.api.link.ControllerCloudLink

public interface ControllerAccess : NodeAccess {

    /**
     * The controller context of the controller.
     */
    public val controller: ControllerContext

    override val link: ControllerCloudLink
}
