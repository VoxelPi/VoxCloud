package net.voxelpi.voxcloud.controller.player

import net.kyori.adventure.identity.Identified
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategories
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityService
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityTracker
import net.voxelpi.voxcloud.cloud.api.util.KeyFilter
import net.voxelpi.voxcloud.cloud.player.AbstractCloudPlayerServiceImpl
import net.voxelpi.voxcloud.controller.ControllerContextImpl
import net.voxelpi.voxcloud.controller.api.player.ControllerPlayerService
import java.util.UUID

class ControllerPlayerServiceImpl(
    private val controller: ControllerContextImpl,
    private val entityService: CloudEntityService,
) : ControllerPlayerService, AbstractCloudPlayerServiceImpl {

    private lateinit var tracker: CloudEntityTracker

    suspend fun init(): Result<Unit> = runCatching {
        tracker = entityService.createEntityTracker(CloudEntityCategories.PLAYER, KeyFilter.Always, "controller player tracker").getOrElse {
            throw IllegalStateException("Unable to create player entity tracker for controller player service", it)
        }
    }

    override fun isOnline(uniqueId: UUID): Boolean {
        return uniqueId in tracker
    }

    override fun isOnline(username: String): Boolean {
        return username in tracker
    }

    override fun player(uniqueId: UUID): ControllerCloudPlayerImpl? {
        return tracker[uniqueId]?.let { ControllerCloudPlayerImpl(controller, it) }
    }

    override fun player(username: String): ControllerCloudPlayerImpl? {
        return tracker[username]?.let { ControllerCloudPlayerImpl(controller, it) }
    }

    override fun player(identity: Identified): ControllerCloudPlayerImpl? {
        return tracker[identity.identity().uuid()]?.let { ControllerCloudPlayerImpl(controller, it) }
    }

    override fun players(): Collection<ControllerCloudPlayerImpl> {
        return tracker.entities.values.map { ControllerCloudPlayerImpl(controller, it) }
    }
}
