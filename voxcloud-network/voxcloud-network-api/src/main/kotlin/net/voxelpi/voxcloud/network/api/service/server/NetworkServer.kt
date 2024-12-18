package net.voxelpi.voxcloud.network.api.service.server

import net.voxelpi.voxcloud.network.api.service.NetworkService

interface NetworkServer : NetworkService {

    val name: String

    val port: Int

    override val template: NetworkServerGroup
}
