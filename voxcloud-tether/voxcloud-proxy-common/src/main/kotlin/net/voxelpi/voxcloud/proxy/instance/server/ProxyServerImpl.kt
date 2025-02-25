package net.voxelpi.voxcloud.proxy.instance.server

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.server.ServerProperties
import net.voxelpi.voxcloud.cloud.api.storage.property.MonitoredPropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.tag.MonitoredTagSet
import net.voxelpi.voxcloud.cloud.instance.server.CloudServerImpl
import net.voxelpi.voxcloud.proxy.api.instance.server.ProxyServer
import net.voxelpi.voxcloud.proxy.api.instance.server.ProxyServerAdapter
import net.voxelpi.voxcloud.proxy.api.player.ProxyCloudPlayer
import net.voxelpi.voxcloud.proxy.instance.ProxyInstanceImpl

class ProxyServerImpl(
    override val id: CloudId,
    override val properties: MonitoredPropertyMap,
    override val tags: MonitoredTagSet,
) : CloudServerImpl, ProxyServer, ProxyInstanceImpl {

    override var adapter: ProxyServerAdapter? = null
        private set

    override val platform: InstancePlatform.Server
        get() = properties[ServerProperties.PLATFORM]!!

    override fun players(): Collection<ProxyCloudPlayer> {
        return adapter?.players() ?: emptyList()
    }

    fun registerAdapter(adapter: ProxyServerAdapter) {
        this.adapter = adapter
    }

    fun unregisterAdapter() {
        this.adapter = null
    }
}
