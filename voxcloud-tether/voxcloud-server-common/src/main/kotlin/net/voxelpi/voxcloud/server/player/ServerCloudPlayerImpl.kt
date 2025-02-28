package net.voxelpi.voxcloud.server.player

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.storage.property.AsyncPropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.property.RemotePropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.tag.AsyncTagSet
import net.voxelpi.voxcloud.cloud.api.storage.tag.RemoteTagSet
import net.voxelpi.voxcloud.cloud.cache.VoxCloudCacheKeys
import net.voxelpi.voxcloud.cloud.player.AsyncCloudPlayerImpl
import net.voxelpi.voxcloud.server.api.player.ServerCloudPlayer
import java.util.UUID

sealed class ServerCloudPlayerImpl : AsyncCloudPlayerImpl, ServerCloudPlayer {

    class Local(
        val player: ServerPlayerImpl,
    ) : ServerCloudPlayerImpl() {

        override val uniqueId: UUID
            get() = player.uniqueId

        override val username: String
            get() = player.username

        override val properties: AsyncPropertyMap
            get() = player.properties.async()

        override val tags: AsyncTagSet
            get() = player.tags.async()
    }

    class Remote(
        override val uniqueId: UUID,
        override val username: String,
        private val cache: CloudCache,
    ) : ServerCloudPlayerImpl() {

        override val properties: AsyncPropertyMap = RemotePropertyMap(cache, VoxCloudCacheKeys.playerProperties(uniqueId))

        override val tags: AsyncTagSet = RemoteTagSet(cache, "player", CloudId.Simple(uniqueId, username))
    }
}
