package net.voxelpi.voxcloud.cloud.user

import net.voxelpi.voxcloud.cloud.api.player.AsyncCloudPlayer
import net.voxelpi.voxcloud.cloud.api.storage.property.PropertyMapView
import net.voxelpi.voxcloud.cloud.api.storage.tag.TagSetView
import net.voxelpi.voxcloud.cloud.api.user.CloudUser
import java.util.UUID

sealed class CloudUserImpl(
    protected val userServiceImpl: CloudUserServiceImpl,
) : CloudUser {

    /**
     * Cloud user implementation for online users (players).
     */
    class Online(
        userServiceImpl: CloudUserServiceImpl,
        val player: AsyncCloudPlayer,
    ) : CloudUserImpl(userServiceImpl) {

        override val uniqueId: UUID
            get() = player.uniqueId

        override val username: String
            get() = player.username

        override suspend fun properties(): PropertyMapView {
            return player.properties.state()
        }

        override suspend fun tags(): TagSetView {
            return player.tags.state()
        }

        override suspend fun isOnline(): Boolean {
            return userServiceImpl.isOnline(uniqueId)
        }
    }

    /**
     * Cloud user implementation for offline users.
     */
    class Offline(
        userServiceImpl: CloudUserServiceImpl,
        override val uniqueId: UUID,
        override val username: String,
    ) : CloudUserImpl(userServiceImpl) {

        override suspend fun properties(): PropertyMapView {
            TODO("Not yet implemented")
        }

        override suspend fun tags(): TagSetView {
            TODO("Not yet implemented")
        }

        override suspend fun isOnline(): Boolean {
            return userServiceImpl.isOnline(uniqueId)
        }
    }
}
