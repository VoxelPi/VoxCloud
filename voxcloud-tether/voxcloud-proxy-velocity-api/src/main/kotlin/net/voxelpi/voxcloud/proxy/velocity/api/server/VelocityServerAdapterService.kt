package net.voxelpi.voxcloud.proxy.velocity.api.server

import com.velocitypowered.api.proxy.server.RegisteredServer
import net.voxelpi.voxcloud.proxy.api.server.ProxyServerAdapter
import net.voxelpi.voxcloud.proxy.api.server.ProxyServerAdapterService
import net.voxelpi.voxcloud.proxy.velocity.api.player.VelocityTetherPlayer

public interface VelocityServerAdapterService : ProxyServerAdapterService<RegisteredServer, VelocityTetherPlayer> {

    /**
     * Returns the registration of the given [velocityServer].
     */
    public fun adapter(velocityServer: RegisteredServer): ProxyServerAdapter<RegisteredServer, VelocityTetherPlayer>
}
