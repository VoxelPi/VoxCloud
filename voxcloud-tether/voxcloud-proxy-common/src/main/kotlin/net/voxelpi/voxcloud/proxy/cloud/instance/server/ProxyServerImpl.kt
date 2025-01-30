package net.voxelpi.voxcloud.proxy.cloud.instance.server

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.storage.property.MutablePropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.tag.MutableTagSet
import net.voxelpi.voxcloud.proxy.api.cloud.instance.server.ProxyServer
import net.voxelpi.voxcloud.proxy.api.server.ProxyServerAdapter
import net.voxelpi.voxcloud.proxy.player.ProxyTetherPlayerImpl

class ProxyServerImpl<S : Any, P : ProxyTetherPlayerImpl>(
    override val id: CloudId,
    override val platform: InstancePlatform.Server,
) : ProxyServer<S, P> {

    override var adapter: ProxyServerAdapter<S, P>? = null

    override val properties: MutablePropertyMap
        get() = TODO("Not yet implemented")

    override val tags: MutableTagSet
        get() = TODO("Not yet implemented")

    override val port: Int
        get() = TODO("Not yet implemented")

    override fun players(): Collection<P> {
        return adapter?.players() ?: emptyList()
    }
}
