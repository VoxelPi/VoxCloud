package net.voxelpi.voxcloud.network.service.server

import net.voxelpi.voxcloud.network.service.NetworkService

interface NetworkServer : NetworkService {

    val name: String

    val port: Int
}
