package net.voxelpi.voxcloud.server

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
import net.voxelpi.voxcloud.cloud.api.instance.server.ServerTags
import net.voxelpi.voxcloud.cloud.instance.server.AbstractCloudServerImpl
import net.voxelpi.voxcloud.cloud.link.protocol.controllerbound.ControllerBoundInstanceLifecycleUpdatePacket
import net.voxelpi.voxcloud.server.adventure.CloudPlayerAudienceHandler
import net.voxelpi.voxcloud.server.api.ServerContext
import net.voxelpi.voxcloud.server.instance.ServerInstanceServiceImpl
import net.voxelpi.voxcloud.server.player.AbstractServerPlayerServiceImpl
import net.voxelpi.voxcloud.tether.TetherOperationMode

abstract class AbstractServerContextImpl(
    open val tether: ServerTetherImpl,
    override val platform: InstancePlatform.Server,
    override val entity: CloudEntitySubscription,
) : ServerContext, AbstractCloudServerImpl {

    override val id: CloudId
        get() = tether.id

    abstract override val playerService: AbstractServerPlayerServiceImpl<*>

    abstract override val instanceService: ServerInstanceServiceImpl

    abstract val cloudPlayerAudienceHandler: CloudPlayerAudienceHandler

    open suspend fun cleanup() {
        // If the server is external, it must destroy its own entity.
        if (tether.mode is TetherOperationMode.External) {
            entity.destroy()
        } else {
            entity.close()
        }
    }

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
    }

    /**
     * Marks this server as offline.
     */
    suspend fun markAsOffline() {
        tags.remove(InstanceTags.ONLINE)
        properties[InstanceProperties.LIFECYCLE_STATE] = InstanceLifecycleState.STOPPING
        tether.link.sendPacketToController(ControllerBoundInstanceLifecycleUpdatePacket(id, InstanceLifecycleState.STOPPING))
    }

    companion object {

        suspend fun acquireServerEntity(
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
                        CloudEntityCategories.SERVER,
                        id
                    ).getOrThrow()
                        ?: throw IllegalStateException("Unable to load tether server cloud data of server '$id'")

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
                        CloudEntityCategories.SERVER,
                        id,
                        initialProperties,
                        initialTags,
                    ).getOrThrow()
                }
            }
        }
    }
}
