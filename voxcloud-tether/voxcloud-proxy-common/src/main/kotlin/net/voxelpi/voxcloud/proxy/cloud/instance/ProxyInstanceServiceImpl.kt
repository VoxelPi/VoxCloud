package net.voxelpi.voxcloud.proxy.cloud.instance

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.proxy.TetherProxyImpl
import net.voxelpi.voxcloud.proxy.api.cloud.instance.ProxyInstanceService
import net.voxelpi.voxcloud.proxy.cloud.instance.server.ProxyServerImpl
import net.voxelpi.voxcloud.proxy.player.ProxyTetherPlayerImpl
import java.util.UUID

class ProxyInstanceServiceImpl<S : Any, P : ProxyTetherPlayerImpl> : ProxyInstanceService<S, P> {

    override fun instance(id: CloudId): ProxyInstanceImpl? {
        TODO("Not yet implemented")
    }

    override fun instance(uniqueId: UUID): ProxyInstanceImpl? {
        TODO("Not yet implemented")
    }

    override fun instance(name: String): ProxyInstanceImpl? {
        TODO("Not yet implemented")
    }

    override fun instance(base: String, index: Int): ProxyInstanceImpl? {
        TODO("Not yet implemented")
    }

    override fun instances(): Collection<ProxyInstanceImpl> {
        TODO("Not yet implemented")
    }

    override fun instanceCount(): Int {
        TODO("Not yet implemented")
    }

    override fun proxy(): TetherProxyImpl? {
        TODO("Not yet implemented")
    }

    override fun server(id: CloudId): ProxyServerImpl<S, P>? {
        TODO("Not yet implemented")
    }

    override fun server(uniqueId: UUID): ProxyServerImpl<S, P>? {
        TODO("Not yet implemented")
    }

    override fun server(name: String): ProxyServerImpl<S, P>? {
        TODO("Not yet implemented")
    }

    override fun server(base: String, index: Int): ProxyServerImpl<S, P>? {
        TODO("Not yet implemented")
    }

    override fun servers(): Collection<ProxyServerImpl<S, P>> {
        TODO("Not yet implemented")
    }

    override fun serverCount(): Int {
        TODO("Not yet implemented")
    }
}
