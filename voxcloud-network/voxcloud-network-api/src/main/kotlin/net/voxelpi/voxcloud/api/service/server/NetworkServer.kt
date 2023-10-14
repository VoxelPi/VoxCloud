package net.voxelpi.voxcloud.api.service.server

import net.voxelpi.voxcloud.api.service.NetworkService

interface NetworkServer : NetworkService {

    val name: String

    val port: Int

    override val group: NetworkServerGroup
}
