package net.voxelpi.voxcloud.cloud.player

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.player.AsyncCloudPlayer
import net.voxelpi.voxcloud.cloud.api.player.CloudPlayer
import net.voxelpi.voxcloud.cloud.api.storage.property.AsyncPropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.property.AsyncSyncPropertyMapAdapter
import net.voxelpi.voxcloud.cloud.api.storage.tag.AsyncSyncTagSetAdapter
import net.voxelpi.voxcloud.cloud.api.storage.tag.AsyncTagSet
import net.voxelpi.voxcloud.cloud.api.user.CloudUser
import java.util.UUID

class AsyncSyncCloudPlayerAdapter(
    private val player: CloudPlayer,
) : AsyncCloudPlayer, AsyncCloudPlayerImpl {

    override val uniqueId: UUID
        get() = player.uniqueId

    override val username: String
        get() = player.username

    override val properties: AsyncPropertyMap
        get() = AsyncSyncPropertyMapAdapter(player.properties)

    override val tags: AsyncTagSet
        get() = AsyncSyncTagSetAdapter(player.tags)

    override suspend fun proxyId(): CloudId {
        return player.proxyId
    }

    override suspend fun serverId(): CloudId? {
        return player.serverId
    }

    override fun user(): CloudUser {
        return player.user()
    }
}
