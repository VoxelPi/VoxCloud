package net.voxelpi.voxcloud.server.cloud

import net.voxelpi.voxcloud.cloud.api.storage.property.AsyncPropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.tag.AsyncTagSet
import net.voxelpi.voxcloud.server.api.cloud.player.ServerCloudPlayer
import net.voxelpi.voxcloud.server.player.ServerPlayerImpl
import java.util.UUID

sealed interface ServerCloudPlayerImpl : ServerCloudPlayer {

    class Local(
        val player: ServerPlayerImpl,
    ) : ServerCloudPlayerImpl {

        override val uniqueId: UUID
            get() = player.uniqueId

        override val username: String
            get() = player.username

        override val properties: AsyncPropertyMap
            get() = player.properties.async()

        override val tags: AsyncTagSet
            get() = player.tags.async()
    }

    class Remote() : ServerCloudPlayerImpl {

        override val uniqueId: UUID
            get() = TODO("Not yet implemented")

        override val username: String
            get() = TODO("Not yet implemented")

        override val properties: AsyncPropertyMap
            get() = TODO("Not yet implemented")

        override val tags: AsyncTagSet
            get() = TODO("Not yet implemented")
    }
}
