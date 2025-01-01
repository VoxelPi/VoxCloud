package net.voxelpi.voxcloud.proxy.velocity.api.server

import com.velocitypowered.api.proxy.server.RegisteredServer
import net.voxelpi.voxcloud.cloud.api.NetworkId
import net.voxelpi.voxcloud.proxy.api.server.ProxyServerRegistry

public interface VelocityProxyServerRegistry : ProxyServerRegistry {

    /**
     * Returns the network id of the given [server].
     */
    public fun networkIdOfServer(server: RegisteredServer): NetworkId
}
