package net.voxelpi.voxcloud.proxy

import kotlinx.coroutines.runBlocking
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.storage.property.MutablePropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.property.MutableSyncedPropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.tag.MutableTagSet
import net.voxelpi.voxcloud.proxy.api.TetherProxy
import net.voxelpi.voxcloud.proxy.cloud.instance.ProxyInstanceImpl
import net.voxelpi.voxcloud.proxy.cloud.instance.proxy.ProxyProxyImpl
import net.voxelpi.voxcloud.tether.TetherInstanceImpl

class TetherProxyImpl(
    id: CloudId,
    cache: CloudCache,
    override val platform: InstancePlatform.Proxy,
) : TetherInstanceImpl(id), ProxyInstanceImpl, TetherProxy, ProxyProxyImpl {

    override val port: Int
        get() = TODO("Not yet implemented")

    override val properties: MutablePropertyMap = runBlocking {
        MutableSyncedPropertyMap.load(cache, "proxy:${id.uniqueId}:properties")
    }

    override val tags: MutableTagSet
        get() = TODO("Not yet implemented")

    init {
        runBlocking {}
    }
}
