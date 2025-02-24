package net.voxelpi.voxcloud.server.player

import net.voxelpi.voxcloud.server.api.player.ServerCloudPlayerService
import java.util.UUID

abstract class ServerCloudPlayerServiceImpl() : ServerCloudPlayerService {

    override suspend fun isOnline(uniqueId: UUID): Boolean {
        // Check if a player with that UUID is on this server.
        if (isOnThisServer(uniqueId)) {
            return true
        }

        // Check if a player with that UUID is on some other server in the cloud.
        TODO("Not yet implemented")
    }

    override suspend fun isOnline(username: String): Boolean {
        // Check if a player with that name is on this server.
        if (isOnThisServer(username)) {
            return true
        }

        // Check if a player with that UUID is on some other server in the cloud.
        TODO("Not yet implemented")
    }

    override suspend fun player(uniqueId: UUID): ServerCloudPlayerImpl? {
        // Check if a player with that UUID is on this server.
        val serverPlayer = serverPlayer(uniqueId)
        if (serverPlayer != null) {
            return ServerCloudPlayerImpl.Local(serverPlayer)
        }

        // Check if a player with that UUID is on some other server in the cloud.
        TODO("Not yet implemented")
    }

    override suspend fun player(username: String): ServerCloudPlayerImpl? {
        // Check if a player with that UUID is on this server.
        val serverPlayer = serverPlayer(username)
        if (serverPlayer != null) {
            return ServerCloudPlayerImpl.Local(serverPlayer)
        }

        // Check if a player with that UUID is on some other server in the cloud.
        TODO("Not yet implemented")
    }

    abstract override fun serverPlayer(uniqueId: UUID): ServerPlayerImpl?

    abstract override fun serverPlayer(username: String): ServerPlayerImpl?

    abstract override fun serverPlayers(): Collection<ServerPlayerImpl>
}
