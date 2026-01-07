package net.voxelpi.voxcloud.server.player

import net.voxelpi.voxcloud.cloud.api.entity.AsyncCloudEntity
import net.voxelpi.voxcloud.cloud.player.AbstractAsyncCloudPlayerImpl
import net.voxelpi.voxcloud.server.api.player.ServerCloudPlayer

sealed class ServerCloudPlayerImpl : AbstractAsyncCloudPlayerImpl, ServerCloudPlayer {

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
