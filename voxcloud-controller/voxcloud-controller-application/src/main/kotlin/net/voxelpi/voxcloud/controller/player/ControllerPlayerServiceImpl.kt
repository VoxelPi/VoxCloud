package net.voxelpi.voxcloud.controller.player

import net.kyori.adventure.identity.Identified
import net.voxelpi.event.EventScope
import net.voxelpi.event.on
import net.voxelpi.event.post
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategories
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityService
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityTracker
import net.voxelpi.voxcloud.cloud.api.entity.event.CloudEntityMonitorEvents
import net.voxelpi.voxcloud.cloud.api.util.KeyFilter
import net.voxelpi.voxcloud.cloud.player.AbstractCloudPlayerServiceImpl
import net.voxelpi.voxcloud.controller.ControllerContextImpl
import net.voxelpi.voxcloud.controller.api.event.player.PlayerJoinNetworkEvent
import net.voxelpi.voxcloud.controller.api.event.player.PlayerLeaveNetworkEvent
import net.voxelpi.voxcloud.controller.api.player.ControllerPlayerService
import java.util.UUID

class ControllerPlayerServiceImpl(
    private val controller: ControllerContextImpl,
    private val entityService: CloudEntityService,
    override val eventScope: EventScope,
) : ControllerPlayerService, AbstractCloudPlayerServiceImpl {

    private lateinit var tracker: CloudEntityTracker

    private val players = mutableMapOf<UUID, ControllerCloudPlayerImpl>()

    suspend fun init(): Result<Unit> = runCatching {
        tracker = entityService.createEntityTracker(CloudEntityCategories.PLAYER, KeyFilter.Always, "controller player tracker").getOrElse {
            throw IllegalStateException("Unable to create player entity tracker for controller player service", it)
        }

        tracker.on<CloudEntityMonitorEvents.StartTrackingEntity> { event ->
            val player = ControllerCloudPlayerImpl(controller, event.entity, eventScope.createSubScope())
                .also { players[it.uniqueId] = it }
            player.eventScope.post(PlayerJoinNetworkEvent(player))
        }
        tracker.on<CloudEntityMonitorEvents.StopTrackingEntity> { event ->
            val player = players[event.entity.uniqueId] ?: return@on
            player.eventScope.post(PlayerLeaveNetworkEvent(player))
            players.remove(event.entity.uniqueId)
        }
    }

    override fun isOnline(uniqueId: UUID): Boolean {
        return uniqueId in tracker
    }

    override fun isOnline(username: String): Boolean {
        return username in tracker
    }

    override fun player(uniqueId: UUID): ControllerCloudPlayerImpl? {
        return tracker[uniqueId]?.let { players[it.uniqueId] }
    }

    override fun player(username: String): ControllerCloudPlayerImpl? {
        return tracker[username]?.let { players[it.uniqueId] }
    }

    override fun player(identity: Identified): ControllerCloudPlayerImpl? {
        return tracker[identity.identity().uuid()]?.let { players[it.uniqueId] }
    }

    override fun players(): Collection<ControllerCloudPlayerImpl> {
        return players.values
    }
}
