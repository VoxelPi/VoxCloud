package net.voxelpi.voxcloud.cloud.player

import net.voxelpi.voxcloud.cloud.api.player.AsyncCloudPlayerService
import java.util.UUID

interface AsyncCloudPlayerServiceImpl : AsyncCloudPlayerService {

    override suspend fun player(uniqueId: UUID): AsyncCloudPlayerImpl?

    override suspend fun player(username: String): AsyncCloudPlayerImpl?
}
