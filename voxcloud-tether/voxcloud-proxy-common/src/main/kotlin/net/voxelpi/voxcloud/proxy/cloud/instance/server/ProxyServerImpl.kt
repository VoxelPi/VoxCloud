package net.voxelpi.voxcloud.proxy.cloud.instance.server

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.storage.property.MutablePropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.tag.MutableTagSet
import net.voxelpi.voxcloud.proxy.api.cloud.instance.server.ProxyServer
import net.voxelpi.voxcloud.proxy.api.player.ProxyTetherPlayer
import net.voxelpi.voxcloud.proxy.api.server.ProxyServerAdapter

class ProxyServerImpl<S : Any, P : Any>(
    override val id: CloudId,
    override val platform: InstancePlatform.Server,
) : ProxyServer<S, P> {

//    override val adapter: ProxyServerAdapter<S, P>?
//        get() = TODO("Not yet implemented")

    override var adapter: ProxyServerAdapter<S, P>? = null
        private set

    override val properties: MutablePropertyMap
        get() = TODO("Not yet implemented")

    override val tags: MutableTagSet
        get() = TODO("Not yet implemented")

    override val port: Int
        get() = TODO("Not yet implemented")

    override fun players(): Collection<ProxyTetherPlayer<P>> {
        return adapter?.players() ?: emptyList()
    }

    fun registerAdapter(adapter: ProxyServerAdapter<S, P>) {
        this.adapter = adapter
    }

    fun unregisterAdapter() {
        this.adapter = null
    }
}
