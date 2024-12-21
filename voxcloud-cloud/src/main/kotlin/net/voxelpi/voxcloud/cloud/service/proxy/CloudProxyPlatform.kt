package net.voxelpi.voxcloud.cloud.service.proxy

import net.voxelpi.voxcloud.cloud.service.CloudServicePlatform

sealed interface CloudProxyPlatform : CloudServicePlatform {

    data object Velocity : CloudProxyPlatform {

        override val id: String = "velocity"
    }
}
