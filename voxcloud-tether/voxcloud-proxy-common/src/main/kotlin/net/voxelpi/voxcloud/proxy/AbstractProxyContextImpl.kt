package net.voxelpi.voxcloud.proxy

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.InstanceLifecycleState
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.InstanceProperties
import net.voxelpi.voxcloud.cloud.api.instance.InstanceTags
import net.voxelpi.voxcloud.cloud.instance.proxy.AbstractCloudProxyImpl
import net.voxelpi.voxcloud.cloud.link.protocol.controllerbound.ControllerBoundInstanceLifecycleUpdatePacket
import net.voxelpi.voxcloud.proxy.api.ProxyContext
import net.voxelpi.voxcloud.proxy.instance.AbstractProxyInstanceServiceImpl
import net.voxelpi.voxcloud.proxy.instance.ProxyInstanceImpl
import net.voxelpi.voxcloud.proxy.player.AbstractProxyPlayerServiceImpl
import net.voxelpi.voxcloud.proxy.player.ProxyPlayerQueueService

abstract class AbstractProxyContextImpl(
    open val tether: ProxyTetherImpl,
    override val platform: InstancePlatform.Proxy,
) : ProxyContext, AbstractCloudProxyImpl, ProxyInstanceImpl {

    override val id: CloudId
        get() = tether.id

    abstract override val playerService: AbstractProxyPlayerServiceImpl

    abstract override val instanceService: AbstractProxyInstanceServiceImpl<*, *, *>

    abstract val joinQueueService: ProxyPlayerQueueService

    open fun cleanup() {}

    /**
     * Marks this server as online.
     */
    suspend fun markAsOnline() {
        tags.add(InstanceTags.ONLINE)
        properties[InstanceProperties.LIFECYCLE_STATE] = InstanceLifecycleState.STARTED
        tether.link.sendPacketToController(ControllerBoundInstanceLifecycleUpdatePacket(id, InstanceLifecycleState.STARTED))
    }

    /**
     * Marks this server as offline.
     */
    suspend fun markAsOffline() {
        tags.remove(InstanceTags.ONLINE)
        properties[InstanceProperties.LIFECYCLE_STATE] = InstanceLifecycleState.STOPPING
        tether.link.sendPacketToController(ControllerBoundInstanceLifecycleUpdatePacket(id, InstanceLifecycleState.STOPPING))
    }
}
