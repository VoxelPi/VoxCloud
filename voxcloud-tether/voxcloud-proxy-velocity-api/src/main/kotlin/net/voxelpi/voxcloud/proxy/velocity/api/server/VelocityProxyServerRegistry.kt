package net.voxelpi.voxcloud.proxy.velocity.api.server

import com.velocitypowered.api.proxy.server.RegisteredServer
import net.voxelpi.voxcloud.cloud.api.NetworkId
import net.voxelpi.voxcloud.proxy.api.server.ProxyServerRegistry

interface VelocityProxyServerRegistry : ProxyServerRegistry {

    /**
     * Returns the network id of the given [server].
     */
    fun networkIdOfServer(server: RegisteredServer): NetworkId
}
