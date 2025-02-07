package net.voxelpi.voxcloud.proxy.cloud.instance.server

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.storage.property.MutablePropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.tag.MutableTagSet
import net.voxelpi.voxcloud.proxy.api.cloud.instance.server.ProxyServer
import net.voxelpi.voxcloud.proxy.api.player.ProxyTetherPlayer
import net.voxelpi.voxcloud.proxy.api.server.ProxyServerAdapter
import net.voxelpi.voxcloud.proxy.cloud.instance.ProxyInstanceImpl

class ProxyServerImpl(
    override val id: CloudId,
    override val platform: InstancePlatform.Server,
    override val properties: MutablePropertyMap,
) : ProxyServer, ProxyInstanceImpl {

    override var adapter: ProxyServerAdapter? = null
        private set

    override val tags: MutableTagSet
        get() = TODO("Not yet implemented")

    override fun players(): Collection<ProxyTetherPlayer> {
        return adapter?.players() ?: emptyList()
    }

    fun registerAdapter(adapter: ProxyServerAdapter) {
        this.adapter = adapter
    }

    fun unregisterAdapter() {
        this.adapter = null
    }
}
