package net.voxelpi.voxcloud.server.api.cloud.player

import net.voxelpi.voxcloud.cloud.api.player.AsyncCloudPlayerService
import java.util.UUID

public interface ServerCloudPlayerService : AsyncCloudPlayerService {

    override suspend fun player(uniqueId: UUID): ServerCloudPlayer?

    override suspend fun player(username: String): ServerCloudPlayer?
}
