package net.voxelpi.voxcloud.api.service

import net.voxelpi.voxcloud.api.service.proxy.NetworkProxy
import net.voxelpi.voxcloud.api.service.server.NetworkServer

interface NetworkServiceService {

    fun proxy(): NetworkProxy

    fun servers(): Collection<NetworkServer>

    fun server(groupId: String, index: Int): NetworkServer?
}
