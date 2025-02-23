package net.voxelpi.voxcloud.cloud.player

import net.voxelpi.voxcloud.cloud.api.player.AsyncCloudPlayer
import net.voxelpi.voxcloud.cloud.api.player.AsyncCloudPlayerService
import net.voxelpi.voxcloud.cloud.api.player.CloudPlayerService
import java.util.UUID

class AsyncSyncCloudPlayerServiceAdapter(
    private val service: CloudPlayerService,
) : AsyncCloudPlayerService, AsyncCloudPlayerServiceImpl {

    override suspend fun isOnline(uniqueId: UUID): Boolean {
        return service.isOnline(uniqueId)
    }

    override suspend fun isOnline(username: String): Boolean {
        return service.isOnline(username)
    }

    override suspend fun player(uniqueId: UUID): AsyncCloudPlayer? {
        return service.player(uniqueId)?.let(::AsyncSyncCloudPlayerAdapter)
    }

    override suspend fun player(username: String): AsyncCloudPlayer? {
        return service.player(username)?.let(::AsyncSyncCloudPlayerAdapter)
    }
}
