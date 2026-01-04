package net.voxelpi.voxcloud.server.player

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.AsyncCloudEntity
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategories
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityService
import net.voxelpi.voxcloud.cloud.player.AsyncCloudPlayerImpl
import net.voxelpi.voxcloud.server.api.player.ServerCloudPlayer
import java.util.UUID

sealed class ServerCloudPlayerImpl : AsyncCloudPlayerImpl, ServerCloudPlayer {

    class Local(
        val player: ServerPlayerImpl,
    ) : ServerCloudPlayerImpl() {

        override val entity: AsyncCloudEntity
            get() = player.entity.async()
    }

    class Remote private constructor(
        override val entity: AsyncCloudEntity,
    ) : ServerCloudPlayerImpl() {

        companion object {

            fun load(uniqueId: UUID, name: String, entityService: CloudEntityService): Result<Remote> = runCatching {
                val id = CloudId.Simple(uniqueId, name)
                val entity = entityService.entity(CloudEntityCategories.PLAYER, id)
                    ?: throw Exception("Unknown player $name with uuid $uniqueId")

                Remote(entity)
            }
        }
    }
}
