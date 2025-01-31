package net.voxelpi.voxcloud.proxy.velocity.api.server

import com.velocitypowered.api.proxy.Player
import com.velocitypowered.api.proxy.server.RegisteredServer
import net.voxelpi.voxcloud.proxy.api.server.ProxyServerAdapter
import net.voxelpi.voxcloud.proxy.api.server.ProxyServerAdapterService

public interface VelocityServerAdapterService : ProxyServerAdapterService<RegisteredServer, Player> {

    /**
     * Returns the registration of the given [velocityServer].
     */
    public fun adapter(velocityServer: RegisteredServer): ProxyServerAdapter<RegisteredServer, Player>
}
