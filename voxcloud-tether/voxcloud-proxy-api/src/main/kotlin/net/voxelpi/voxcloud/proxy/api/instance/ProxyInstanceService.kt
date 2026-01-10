package net.voxelpi.voxcloud.proxy.api.instance

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstanceService
import net.voxelpi.voxcloud.proxy.api.ProxyContext
import net.voxelpi.voxcloud.proxy.api.instance.server.ProxyServer
import java.util.UUID

public interface ProxyInstanceService : CloudInstanceService {

    override fun instance(id: CloudId): ProxyInstance?

    override fun instance(uniqueId: UUID): ProxyInstance?

    override fun instance(name: String): ProxyInstance?

    override fun instance(base: String, index: Int): ProxyInstance?

    override fun proxy(): ProxyContext?

    override fun server(id: CloudId): ProxyServer?

    override fun server(uniqueId: UUID): ProxyServer?

    override fun server(name: String): ProxyServer?

    override fun server(base: String, index: Int): ProxyServer?

    override fun servers(): Map<CloudId, ProxyServer>

    override fun findAllServers(tags: Set<Key>): Collection<ProxyServer>

    override fun findAnyServer(tags: Set<Key>): ProxyServer?

    override fun serverCount(): Int
}
