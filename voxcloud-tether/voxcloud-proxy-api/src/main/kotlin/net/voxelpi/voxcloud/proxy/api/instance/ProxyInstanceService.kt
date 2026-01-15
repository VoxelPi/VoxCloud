package net.voxelpi.voxcloud.proxy.api.instance

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstanceService
import net.voxelpi.voxcloud.cloud.api.util.KeyFilter
import net.voxelpi.voxcloud.proxy.api.ProxyContext
import net.voxelpi.voxcloud.proxy.api.instance.server.ProxyServer
import java.util.UUID

public interface ProxyInstanceService<out S : ProxyServer, out P : ProxyContext> : CloudInstanceService {

    override fun proxy(): P

    override fun server(id: CloudId): S?

    override fun server(uniqueId: UUID): S?

    override fun server(name: String): S?

    override fun server(base: String, index: Int): S?

    override fun servers(): Map<CloudId, S>

    override fun filterServers(tagFilter: KeyFilter): Collection<S>

    override fun selectServer(tagFilter: KeyFilter): S?

    @Deprecated("Use filterServers() instead for complex filters", replaceWith = ReplaceWith("filterServers()"), level = DeprecationLevel.ERROR)
    override fun findAllServers(tags: Set<Key>): Collection<S>

    @Deprecated("Use selectServer() instead for complex filters", replaceWith = ReplaceWith("selectServer()"), level = DeprecationLevel.ERROR)
    override fun findAnyServer(tags: Set<Key>): S?

    override fun serverCount(): Int
}
