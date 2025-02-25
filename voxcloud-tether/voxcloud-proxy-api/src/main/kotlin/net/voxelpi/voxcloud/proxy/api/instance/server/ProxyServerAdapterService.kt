package net.voxelpi.voxcloud.proxy.api.instance.server

public interface ProxyServerAdapterService {

    /**
     * Returns the registration of the given [server].
     * This may be null as only fully started servers are registered.
     */
    public fun adapter(server: ProxyServer): ProxyServerAdapter?
}
