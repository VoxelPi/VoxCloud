package net.voxelpi.voxcloud.controller.player

import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategories
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityService
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityTracker
import net.voxelpi.voxcloud.cloud.api.util.KeyFilter
import net.voxelpi.voxcloud.cloud.player.CloudPlayerServiceImpl
import net.voxelpi.voxcloud.controller.api.player.ControllerCloudPlayerService
import java.util.UUID

class ControllerCloudPlayerServiceImpl(
    private val entityService: CloudEntityService,
) : ControllerCloudPlayerService, CloudPlayerServiceImpl {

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
        return tracker[uniqueId]?.let(::ControllerCloudPlayerImpl)
    }

    override fun player(username: String): ControllerCloudPlayerImpl? {
        return tracker[username]?.let(::ControllerCloudPlayerImpl)
    }

    override fun players(): Collection<ControllerCloudPlayerImpl> {
        return tracker.entities.values.map(::ControllerCloudPlayerImpl)
    }
}
