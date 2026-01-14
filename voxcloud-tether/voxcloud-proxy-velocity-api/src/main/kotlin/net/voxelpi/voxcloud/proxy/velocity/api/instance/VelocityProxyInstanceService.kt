package net.voxelpi.voxcloud.proxy.velocity.api.instance

import com.velocitypowered.api.proxy.server.RegisteredServer
import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.proxy.api.instance.ProxyInstanceService
import net.voxelpi.voxcloud.proxy.velocity.api.VelocityProxyContext
import net.voxelpi.voxcloud.proxy.velocity.api.instance.server.VelocityProxyServer
import java.util.UUID

public interface VelocityProxyInstanceService : ProxyInstanceService {

    override fun findAllServers(tags: Set<Key>): Collection<VelocityProxyServer>

    override fun findAnyServer(tags: Set<Key>): VelocityProxyServer?

    override fun serverIds(): Set<CloudId>

    override fun serverCount(): Int

    override fun instance(id: CloudId): VelocityProxyInstance?

    override fun instance(uniqueId: UUID): VelocityProxyInstance?

    override fun instance(name: String): VelocityProxyInstance?

    override fun instance(base: String, index: Int): VelocityProxyInstance?

    override fun proxy(): VelocityProxyContext

    override fun server(id: CloudId): VelocityProxyServer?

    override fun server(uniqueId: UUID): VelocityProxyServer?

    override fun server(name: String): VelocityProxyServer?

    override fun server(base: String, index: Int): VelocityProxyServer?

    public fun server(registeredServer: RegisteredServer): VelocityProxyServer

    override fun servers(): Map<CloudId, VelocityProxyServer>
}
