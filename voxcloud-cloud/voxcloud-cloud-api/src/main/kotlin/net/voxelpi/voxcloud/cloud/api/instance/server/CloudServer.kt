package net.voxelpi.voxcloud.cloud.api.instance.server

import net.voxelpi.voxcloud.cloud.api.instance.CloudInstance

interface CloudServer : CloudInstance {

    val name: String

    val port: Int
}
