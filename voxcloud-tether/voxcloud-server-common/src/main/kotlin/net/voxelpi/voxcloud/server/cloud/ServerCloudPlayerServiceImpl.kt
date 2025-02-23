package net.voxelpi.voxcloud.server.cloud

import net.voxelpi.voxcloud.server.api.cloud.player.ServerCloudPlayer
import net.voxelpi.voxcloud.server.api.cloud.player.ServerCloudPlayerService
import net.voxelpi.voxcloud.server.api.player.ServerPlayerService
import java.util.UUID

class ServerCloudPlayerServiceImpl(
    private val tetherPlayerService: ServerPlayerService,
) : ServerCloudPlayerService {

    override suspend fun isOnline(uniqueId: UUID): Boolean {
        TODO("Not yet implemented")
    }

    override suspend fun isOnline(username: String): Boolean {
        TODO("Not yet implemented")
    }

    override suspend fun player(uniqueId: UUID): ServerCloudPlayer? {
        TODO("Not yet implemented")
    }

    override suspend fun player(username: String): ServerCloudPlayer? {
        TODO("Not yet implemented")
    }
}
