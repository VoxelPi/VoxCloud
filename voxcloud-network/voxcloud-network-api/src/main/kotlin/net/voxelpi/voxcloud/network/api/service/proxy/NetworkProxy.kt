package net.voxelpi.voxcloud.network.api.service.proxy

import net.voxelpi.voxcloud.network.api.service.NetworkService

interface NetworkProxy : NetworkService {

    override val template: NetworkProxyGroup

    companion object {
        const val SERVICE_NAME = "proxy"
    }
}
