package net.voxelpi.voxcloud.proxy.api.cloud.instance

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstanceService
import net.voxelpi.voxcloud.proxy.api.TetherProxy
import net.voxelpi.voxcloud.proxy.api.cloud.instance.server.ProxyServer
import java.util.UUID

public interface ProxyInstanceService : CloudInstanceService {

    override fun instance(id: CloudId): ProxyInstance?

    override fun instance(uniqueId: UUID): ProxyInstance?

    override fun instance(name: String): ProxyInstance?

    override fun instance(base: String, index: Int): ProxyInstance?

    override fun instances(): Collection<ProxyInstance>

    override fun instanceCount(): Int

    override fun proxy(): TetherProxy?

    override fun server(id: CloudId): ProxyServer?

    override fun server(uniqueId: UUID): ProxyServer?

    override fun server(name: String): ProxyServer?

    override fun server(base: String, index: Int): ProxyServer?

    override fun servers(): Collection<ProxyServer>

    override fun serverCount(): Int
}
