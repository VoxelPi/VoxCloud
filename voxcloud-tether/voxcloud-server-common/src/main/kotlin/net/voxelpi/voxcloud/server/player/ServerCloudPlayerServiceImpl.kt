package net.voxelpi.voxcloud.server.player

import net.kyori.adventure.identity.Identified
import net.voxelpi.mclib.api.profile.MinecraftIdentity
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategories
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityService
import net.voxelpi.voxcloud.server.api.player.ServerCloudPlayerService
import java.util.UUID

abstract class ServerCloudPlayerServiceImpl(
    protected val entityService: CloudEntityService,
) : ServerCloudPlayerService {

    override fun isOnline(uniqueId: UUID): Boolean {
        // Check if a player with that UUID is on this server.
        if (isOnThisServer(uniqueId)) {
            return true
        }

        // Check if a player with that UUID is on some other server in the cloud.
        return entityService.entityExists(CloudEntityCategories.PLAYER, uniqueId)
    }

    override fun isOnline(username: String): Boolean {
        // Check if a player with that name is on this server.
        if (isOnThisServer(username)) {
            return true
        }

        // Check if a player with that name is on some other server in the cloud.
        return entityService.entityExists(CloudEntityCategories.PLAYER, username)
    }

    override fun player(uniqueId: UUID): ServerCloudPlayerImpl? {
        // Check if a player with that UUID is on this server.
        serverPlayer(uniqueId)?.let { serverPlayer ->
            return ServerCloudPlayerImpl.Local(serverPlayer)
        }

        // Check if a player with that UUID is on some other server in the cloud.
        val entityId = entityService.entityId(CloudEntityCategories.PLAYER, uniqueId)
            ?: return null

        // Return remote player.
        return entityService.entity(CloudEntityCategories.PLAYER, entityId)?.let(ServerCloudPlayerImpl::Remote)
            ?: throw IllegalStateException("Unable to load player entity of player ${entityId.name} (${entityId.uniqueId})")
    }

    override fun player(username: String): ServerCloudPlayerImpl? {
        // Check if a player with that username is on this server.
        serverPlayer(username)?.let { serverPlayer ->
            return ServerCloudPlayerImpl.Local(serverPlayer)
        }

        // Check if a player with that username is on some other server in the cloud.
        val entityId = entityService.entityId(CloudEntityCategories.PLAYER, username)
            ?: return null

        // Return remote player.
        return entityService.entity(CloudEntityCategories.PLAYER, entityId)?.let(ServerCloudPlayerImpl::Remote)
            ?: throw IllegalStateException("Unable to load player entity of player ${entityId.name} (${entityId.uniqueId})")
    }

    override fun player(identity: Identified): ServerCloudPlayerImpl? {
        return player(identity.identity().uuid())
    }

    override fun playerIdentities(): Set<MinecraftIdentity> {
        return entityService.entityIds(CloudEntityCategories.PLAYER).map { MinecraftIdentity(it.uniqueId, it.name) }.toSet()
    }

    abstract override fun serverPlayer(uniqueId: UUID): ServerPlayerImpl?

    abstract override fun serverPlayer(username: String): ServerPlayerImpl?

    abstract override fun serverPlayers(): Collection<ServerPlayerImpl>
}
