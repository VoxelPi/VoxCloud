package net.voxelpi.voxcloud.controller.instance.proxy

import net.voxelpi.voxcloud.controller.instance.ControllerInstancePlatform

sealed interface ControllerProxyPlatform : ControllerInstancePlatform {

    data object Velocity : ControllerProxyPlatform {

        override val id: String = "velocity"
    }
}
