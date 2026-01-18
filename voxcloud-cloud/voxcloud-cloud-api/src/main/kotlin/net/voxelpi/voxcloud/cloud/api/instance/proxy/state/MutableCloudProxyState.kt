package net.voxelpi.voxcloud.cloud.api.instance.proxy.state

import net.voxelpi.voxcloud.cloud.api.entity.property.state.PropertyMapState
import net.voxelpi.voxcloud.cloud.api.entity.state.MutableCloudEntityState
import net.voxelpi.voxcloud.cloud.api.entity.tag.state.TagSetState
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.proxy.ProxyProperties

public data class MutableCloudProxyState(
    override val entity: MutableCloudEntityState,
) : CloudProxyState {

    override val properties: PropertyMapState
        get() = entity.properties

    override val tags: TagSetState
        get() = entity.tags

    override val platform: InstancePlatform.Proxy
        get() = properties[ProxyProperties.PLATFORM] ?: throw IllegalArgumentException("Proxy platform property is not set for proxy state $id")

    override fun proxyState(): CloudProxyState {
        return mutableCopy()
    }

    override fun mutableCopy(): MutableCloudProxyState {
        return MutableCloudProxyState(entity.mutableCopy())
    }
}
