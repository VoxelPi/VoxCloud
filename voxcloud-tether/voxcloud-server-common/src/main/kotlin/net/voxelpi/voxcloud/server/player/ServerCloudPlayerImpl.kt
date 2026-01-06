package net.voxelpi.voxcloud.server.player

import net.voxelpi.voxcloud.cloud.api.entity.AsyncCloudEntity
import net.voxelpi.voxcloud.cloud.player.AsyncCloudPlayerImpl
import net.voxelpi.voxcloud.server.api.player.ServerCloudPlayer

sealed class ServerCloudPlayerImpl : AsyncCloudPlayerImpl, ServerCloudPlayer {

    class Local(
        val player: ServerPlayerImpl,
    ) : ServerCloudPlayerImpl() {

        override val entity: AsyncCloudEntity
            get() = player.entity.async()
    }

    class Remote(
        override val entity: AsyncCloudEntity,
    ) : ServerCloudPlayerImpl()
}
