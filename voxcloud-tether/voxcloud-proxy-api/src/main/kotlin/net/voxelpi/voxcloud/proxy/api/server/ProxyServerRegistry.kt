package net.voxelpi.voxcloud.proxy.api.server

import net.voxelpi.voxcloud.cloud.api.NetworkId

interface ProxyServerRegistry {

    fun isRegistered(id: NetworkId): Boolean
}
