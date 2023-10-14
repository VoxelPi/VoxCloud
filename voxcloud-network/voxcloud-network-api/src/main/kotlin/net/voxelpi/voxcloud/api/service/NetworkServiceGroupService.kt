package net.voxelpi.voxcloud.api.service

import net.voxelpi.voxcloud.api.service.proxy.NetworkProxyGroup
import net.voxelpi.voxcloud.api.service.server.NetworkServerGroup

interface NetworkServiceGroupService {

    fun proxyGroup(): NetworkProxyGroup

    fun serverGroup(id: String): NetworkServerGroup
}
