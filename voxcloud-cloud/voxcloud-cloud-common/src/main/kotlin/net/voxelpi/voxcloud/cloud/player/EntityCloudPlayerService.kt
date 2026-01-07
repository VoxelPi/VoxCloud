package net.voxelpi.voxcloud.cloud.player

import net.voxelpi.mclib.api.profile.MinecraftIdentity
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategories
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityService
import java.util.UUID

class EntityCloudPlayerService(
    private val entityService: CloudEntityService,
) : AbstractAsyncCloudPlayerServiceImpl {

    override suspend fun player(uniqueId: UUID): EntityCloudPlayer? {
        return entityService.entity(CloudEntityCategories.PLAYER, uniqueId)?.let(::EntityCloudPlayer)
    }

    override suspend fun player(username: String): EntityCloudPlayer? {
        return entityService.entity(CloudEntityCategories.PLAYER, username)?.let(::EntityCloudPlayer)
    }

    override fun isOnline(uniqueId: UUID): Boolean {
        return entityService.entityExists(CloudEntityCategories.PLAYER, uniqueId)
    }

    override fun isOnline(username: String): Boolean {
        return entityService.entityExists(CloudEntityCategories.PLAYER, username)
    }

    override fun playerIdentities(): Set<MinecraftIdentity> {
        return entityService.entityIds(CloudEntityCategories.PLAYER).map { MinecraftIdentity(it.uniqueId, it.name) }.toSet()
    }
}
