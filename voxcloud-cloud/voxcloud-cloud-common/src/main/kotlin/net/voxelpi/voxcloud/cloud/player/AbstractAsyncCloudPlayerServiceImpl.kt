package net.voxelpi.voxcloud.cloud.player

import net.voxelpi.voxcloud.cloud.api.player.AsyncCloudPlayerService
import java.util.UUID

interface AbstractAsyncCloudPlayerServiceImpl : AsyncCloudPlayerService {

    override suspend fun player(uniqueId: UUID): AbstractAsyncCloudPlayerImpl?

    override suspend fun player(username: String): AbstractAsyncCloudPlayerImpl?
}
