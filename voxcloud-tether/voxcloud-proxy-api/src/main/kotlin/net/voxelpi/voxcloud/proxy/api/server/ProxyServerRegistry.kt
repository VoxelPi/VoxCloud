package net.voxelpi.voxcloud.proxy.api.server

import net.voxelpi.voxcloud.cloud.api.NetworkId

public interface ProxyServerRegistry {

    public fun isRegistered(id: NetworkId): Boolean
}
