package net.voxelpi.voxcloud.cloud.player

import net.voxelpi.mclib.api.profile.MinecraftIdentity
import net.voxelpi.voxcloud.cloud.api.player.AsyncCloudPlayerService
import net.voxelpi.voxcloud.cloud.api.player.CloudPlayerService
import java.util.UUID

class AsyncSyncCloudPlayerServiceAdapter(
    private val service: CloudPlayerService,
) : AsyncCloudPlayerService, AsyncCloudPlayerServiceImpl {

    override fun isOnline(uniqueId: UUID): Boolean {
        return service.isOnline(uniqueId)
    }

    override fun isOnline(username: String): Boolean {
        return service.isOnline(username)
    }

    override suspend fun player(uniqueId: UUID): AsyncCloudPlayerImpl? {
        return service.player(uniqueId)?.let(::AsyncSyncCloudPlayerAdapter)
    }

    override suspend fun player(username: String): AsyncCloudPlayerImpl? {
        return service.player(username)?.let(::AsyncSyncCloudPlayerAdapter)
    }

    override fun playerIdentities(): Collection<MinecraftIdentity> {
        return service.playerIdentities()
    }
}
