package net.voxelpi.voxcloud.cloud.service.server

import net.voxelpi.voxcloud.cloud.service.CloudServicePlatform

sealed interface CloudServerPlatform : CloudServicePlatform {

    data object Paper : CloudServerPlatform {

        override val id: String = "paper"
    }

    data object Fabric : CloudServerPlatform {

        override val id: String = "fabric"
    }
}
