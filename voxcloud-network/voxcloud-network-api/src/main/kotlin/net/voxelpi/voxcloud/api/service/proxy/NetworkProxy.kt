package net.voxelpi.voxcloud.api.service.proxy

import net.voxelpi.voxcloud.api.service.NetworkService
import net.voxelpi.voxcloud.api.service.server.NetworkServerGroup

interface NetworkProxy : NetworkService {

    override val group: NetworkProxyGroup
}
