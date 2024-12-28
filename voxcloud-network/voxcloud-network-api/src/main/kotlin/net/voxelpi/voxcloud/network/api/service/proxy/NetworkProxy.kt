package net.voxelpi.voxcloud.network.api.service.proxy

import net.voxelpi.voxcloud.network.api.service.NetworkService

interface NetworkProxy : NetworkService {

    companion object {
        const val SERVICE_NAME = "proxy"
    }
}
