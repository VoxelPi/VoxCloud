package net.voxelpi.voxcloud.proxy.api.server

import net.voxelpi.voxcloud.proxy.api.cloud.instance.server.ProxyServer

public interface ProxyServerAdapterService<S : Any, P : Any> {

    /**
     * Returns the registration of the given [server].
     * This may be null as only fully started servers are registered.
     */
    public fun adapter(server: ProxyServer<S, P>): ProxyServerAdapter<S, P>?
}
