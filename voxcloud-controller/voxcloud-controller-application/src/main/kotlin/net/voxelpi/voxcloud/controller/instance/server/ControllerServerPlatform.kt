package net.voxelpi.voxcloud.controller.instance.server

import net.voxelpi.voxcloud.controller.instance.ControllerInstancePlatform

sealed interface ControllerServerPlatform : ControllerInstancePlatform {

    data object Paper : ControllerServerPlatform {

        override val id: String = "paper"
    }

    data object Fabric : ControllerServerPlatform {

        override val id: String = "fabric"
    }
}
