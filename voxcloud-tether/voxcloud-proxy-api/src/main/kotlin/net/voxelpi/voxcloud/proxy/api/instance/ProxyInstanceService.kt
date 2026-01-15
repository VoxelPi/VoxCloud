package net.voxelpi.voxcloud.proxy.api.instance

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstanceService
import net.voxelpi.voxcloud.proxy.api.ProxyContext
import net.voxelpi.voxcloud.proxy.api.instance.server.ProxyServer
import java.util.UUID

public interface ProxyInstanceService<out I : ProxyInstance, out S : ProxyServer, out P : ProxyContext> : CloudInstanceService {

    override fun instance(id: CloudId): I?

    override fun instance(uniqueId: UUID): I?

    override fun instance(name: String): I?

    override fun instance(base: String, index: Int): I?

    override fun proxy(): P

    override fun server(id: CloudId): S?

    override fun server(uniqueId: UUID): S?

    override fun server(name: String): S?

    override fun server(base: String, index: Int): S?

    override fun servers(): Map<CloudId, S>

    override fun findAllServers(tags: Set<Key>): Collection<S>

    override fun findAnyServer(tags: Set<Key>): S?

    override fun serverCount(): Int
}
