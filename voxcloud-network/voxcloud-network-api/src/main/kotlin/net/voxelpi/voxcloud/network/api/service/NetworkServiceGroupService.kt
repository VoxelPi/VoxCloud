package net.voxelpi.voxcloud.network.api.service

import net.voxelpi.voxcloud.network.api.service.proxy.NetworkProxyGroup
import net.voxelpi.voxcloud.network.api.service.server.NetworkServerGroup

interface NetworkServiceGroupService {

    fun proxyGroup(): NetworkProxyGroup

    fun serverGroup(id: String): NetworkServerGroup
}
