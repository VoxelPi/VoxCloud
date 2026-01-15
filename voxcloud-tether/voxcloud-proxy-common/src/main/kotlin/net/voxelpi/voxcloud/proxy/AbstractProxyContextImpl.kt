package net.voxelpi.voxcloud.proxy

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategories
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityService
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntitySubscription
import net.voxelpi.voxcloud.cloud.api.entity.property.state.MutablePropertyMapPatch
import net.voxelpi.voxcloud.cloud.api.entity.property.state.MutablePropertyMapState
import net.voxelpi.voxcloud.cloud.api.entity.tag.state.MutableTagSetState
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
import net.voxelpi.voxcloud.tether.TetherOperationMode

abstract class AbstractProxyContextImpl(
    open val tether: ProxyTetherImpl,
    override val platform: InstancePlatform.Proxy,
    override val entity: CloudEntitySubscription,
) : ProxyContext, AbstractCloudProxyImpl, ProxyInstanceImpl {

    override val id: CloudId
        get() = tether.id

    abstract override val playerService: AbstractProxyPlayerServiceImpl<*>

    abstract override val instanceService: AbstractProxyInstanceServiceImpl<*, *>

    abstract val joinQueueService: ProxyPlayerQueueService

    open suspend fun cleanup() {
        // If the proxy is external, it must destroy its own entity.
        if (tether.mode is TetherOperationMode.External) {
            entity.destroy()
        } else {
            entity.close()
        }
    }

    /**
     * Marks this proxy as online.
     */
    suspend fun markAsOnline() {
        tags.add(InstanceTags.ONLINE)
        properties[InstanceProperties.LIFECYCLE_STATE] = InstanceLifecycleState.STARTED
        tether.link.sendPacketToController(ControllerBoundInstanceLifecycleUpdatePacket(id, InstanceLifecycleState.STARTED))
    }

    /**
     * Marks this proxy as offline.
     */
    suspend fun markAsOffline() {
        tags.remove(InstanceTags.ONLINE)
        properties[InstanceProperties.LIFECYCLE_STATE] = InstanceLifecycleState.STOPPING
        tether.link.sendPacketToController(ControllerBoundInstanceLifecycleUpdatePacket(id, InstanceLifecycleState.STOPPING))
    }

    companion object {

        suspend fun acquireProxyEntity(
            id: CloudId,
            entityService: CloudEntityService,
            mode: TetherOperationMode,
            properties: (MutablePropertyMapPatch.() -> Unit)? = null,
            tags: Set<Key>? = null,
        ): Result<CloudEntitySubscription> = runCatching {
            when (mode) {
                TetherOperationMode.Managed -> {
                    // Load the cloud entity of this server (created by the controller).
                    val entity = entityService.subscribeToEntity(
                        CloudEntityCategories.PROXY,
                    ).getOrThrow()
                        ?: throw IllegalStateException("Unable to load tether proxy cloud data of proxy '$id'")

                    // Update entity state.
                    properties?.let { entity.properties.modify(it) }
                    tags?.let { entity.tags.addAll(it) }

                    // Return the entity.
                    entity
                }
                is TetherOperationMode.External -> {
                    // Create the initial property map state of the entity.
                    val initialProperties = MutablePropertyMapState(mode.properties.toMutableMap())
                    properties?.let { initialProperties.applyPatch(it) }

                    // Create the initial tag set state of the entity.
                    val initialTags = MutableTagSetState(mode.tags.toMutableSet())
                    initialTags.add(InstanceTags.EXTERNAL)
                    tags?.let { initialTags.addAll(it) }

                    // Create a new cloud entity for this server.
                    entityService.createEntity(
                        CloudEntityCategories.PROXY,
                        id,
                        initialProperties,
                        initialTags,
                    ).getOrThrow()
                }
            }
        }
    }
}
