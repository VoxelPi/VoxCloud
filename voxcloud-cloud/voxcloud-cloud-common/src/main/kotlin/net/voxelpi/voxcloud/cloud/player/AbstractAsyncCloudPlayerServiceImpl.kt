package net.voxelpi.voxcloud.cloud.player

import net.kyori.adventure.identity.Identified
import net.voxelpi.voxcloud.cloud.api.player.AsyncCloudPlayerService
import java.util.UUID

interface AbstractAsyncCloudPlayerServiceImpl : AsyncCloudPlayerService {

    override fun player(uniqueId: UUID): AbstractAsyncCloudPlayerImpl?

    override fun player(username: String): AbstractAsyncCloudPlayerImpl?

    override fun player(identity: Identified): AbstractAsyncCloudPlayerImpl?
}
