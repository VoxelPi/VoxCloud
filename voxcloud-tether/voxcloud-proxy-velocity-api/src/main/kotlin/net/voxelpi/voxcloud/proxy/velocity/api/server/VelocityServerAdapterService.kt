package net.voxelpi.voxcloud.proxy.velocity.api.server

import com.velocitypowered.api.proxy.server.RegisteredServer
import net.voxelpi.voxcloud.proxy.api.instance.server.ProxyServerAdapter
import net.voxelpi.voxcloud.proxy.api.instance.server.ProxyServerAdapterService

public interface VelocityServerAdapterService : ProxyServerAdapterService {

    /**
     * Returns the registration of the given [velocityServer].
     */
    public fun adapter(velocityServer: RegisteredServer): ProxyServerAdapter
}
