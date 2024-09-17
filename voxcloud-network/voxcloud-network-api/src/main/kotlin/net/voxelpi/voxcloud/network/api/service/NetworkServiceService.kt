package net.voxelpi.voxcloud.network.api.service

import net.voxelpi.voxcloud.network.api.service.proxy.NetworkProxy
import net.voxelpi.voxcloud.network.api.service.server.NetworkServer

interface NetworkServiceService {

    fun proxy(): NetworkProxy

    fun servers(): Collection<NetworkServer>

    fun server(groupId: String, index: Int): NetworkServer?
}
