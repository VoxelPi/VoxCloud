package net.voxelpi.voxcloud.cloud.player

import net.kyori.adventure.identity.Identified
import net.voxelpi.mclib.api.profile.MinecraftIdentity
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategories
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityService
import java.util.UUID

class EntityCloudPlayerService(
    private val entityService: CloudEntityService,
) : AbstractAsyncCloudPlayerServiceImpl {

    override fun player(uniqueId: UUID): EntityCloudPlayer? {
        return entityService.entity(CloudEntityCategories.PLAYER, uniqueId)?.let(::EntityCloudPlayer)
    }

    override fun player(username: String): EntityCloudPlayer? {
        return entityService.entity(CloudEntityCategories.PLAYER, username)?.let(::EntityCloudPlayer)
    }

    override fun player(identity: Identified): AbstractAsyncCloudPlayerImpl? {
        return entityService.entity(CloudEntityCategories.PLAYER, identity.identity().uuid())?.let(::EntityCloudPlayer)
    }

    override fun isOnline(uniqueId: UUID): Boolean {
        return entityService.entityExists(CloudEntityCategories.PLAYER, uniqueId)
    }

    override fun isOnline(username: String): Boolean {
        return entityService.entityExists(CloudEntityCategories.PLAYER, username)
    }

    override fun players(): Collection<EntityCloudPlayer> {
        return entityService.entities(CloudEntityCategories.PLAYER).values.map(::EntityCloudPlayer)
    }

    override fun playerIdentities(): Set<MinecraftIdentity> {
        return entityService.entityIds(CloudEntityCategories.PLAYER).map { MinecraftIdentity(it.uniqueId, it.name) }.toSet()
    }
}
