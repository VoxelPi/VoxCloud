package net.voxelpi.voxcloud.api.service.proxy

import net.voxelpi.voxcloud.api.service.NetworkService

interface NetworkProxy : NetworkService {

    override val group: NetworkProxyGroup
}
