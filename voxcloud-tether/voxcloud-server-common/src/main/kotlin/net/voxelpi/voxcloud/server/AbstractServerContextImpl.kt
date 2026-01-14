package net.voxelpi.voxcloud.server

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.InstanceLifecycleState
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.InstanceProperties
import net.voxelpi.voxcloud.cloud.api.instance.InstanceTags
import net.voxelpi.voxcloud.cloud.api.instance.server.ServerTags
import net.voxelpi.voxcloud.cloud.instance.server.AbstractCloudServerImpl
import net.voxelpi.voxcloud.cloud.link.protocol.controllerbound.ControllerBoundInstanceLifecycleUpdatePacket
import net.voxelpi.voxcloud.cloud.link.protocol.proxybound.ProxyBoundRegisterServerPacket
import net.voxelpi.voxcloud.cloud.link.protocol.proxybound.ProxyBoundUnregisterServerPacket
import net.voxelpi.voxcloud.server.adventure.CloudPlayerAudienceHandler
import net.voxelpi.voxcloud.server.api.ServerContext
import net.voxelpi.voxcloud.server.instance.ServerInstanceServiceImpl
import net.voxelpi.voxcloud.server.player.AbstractServerPlayerServiceImpl

abstract class AbstractServerContextImpl(
    open val tether: ServerTetherImpl,
    override val platform: InstancePlatform.Server,
) : ServerContext, AbstractCloudServerImpl {

    override val id: CloudId
        get() = tether.id

    abstract override val playerService: AbstractServerPlayerServiceImpl

    abstract override val instanceService: ServerInstanceServiceImpl

    abstract val cloudPlayerAudienceHandler: CloudPlayerAudienceHandler

    open fun cleanup() {}

    override suspend fun markAsOpen() {
        tags.add(ServerTags.OPEN)
    }

    override suspend fun markAsClosed() {
        tags.remove(ServerTags.OPEN)
    }

    /**
     * Marks this server as online.
     */
    suspend fun markAsOnline() {
        tags.add(InstanceTags.ONLINE)
        properties[InstanceProperties.LIFECYCLE_STATE] = InstanceLifecycleState.STARTED
        tether.link.sendPacketToController(ControllerBoundInstanceLifecycleUpdatePacket(id, InstanceLifecycleState.STARTED))
        tether.link.sendPacketToProxy(ProxyBoundRegisterServerPacket(id, tether.port))
    }

    /**
     * Marks this server as offline.
     */
    suspend fun markAsOffline() {
        tags.remove(InstanceTags.ONLINE)
        properties[InstanceProperties.LIFECYCLE_STATE] = InstanceLifecycleState.STOPPING
        tether.link.sendPacketToController(ControllerBoundInstanceLifecycleUpdatePacket(id, InstanceLifecycleState.STOPPING))
        tether.link.sendPacketToProxy(ProxyBoundUnregisterServerPacket(id))
    }
}
