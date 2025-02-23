package net.voxelpi.voxcloud.cloud.user

import net.voxelpi.voxcloud.cloud.api.player.AsyncCloudPlayerService
import net.voxelpi.voxcloud.cloud.api.player.CloudPlayerService
import net.voxelpi.voxcloud.cloud.api.user.CloudUser
import net.voxelpi.voxcloud.cloud.api.user.CloudUserService
import net.voxelpi.voxcloud.cloud.player.AsyncSyncCloudPlayerServiceAdapter
import net.voxelpi.voxcloud.cloud.user.data.CloudUserDataStorage
import java.util.UUID

class CloudUserServiceImpl(
    private val playerService: AsyncCloudPlayerService,
    private val userDataStorage: CloudUserDataStorage,
) : CloudUserService {

    constructor(
        playerService: CloudPlayerService,
        userDataStorage: CloudUserDataStorage,
    ) : this(AsyncSyncCloudPlayerServiceAdapter(playerService), userDataStorage)

    override suspend fun user(uniqueId: UUID): CloudUser? {
        val player = playerService.player(uniqueId)
        if (player != null) {
            return CloudUserImpl.Online(this, player)
        }

        val userData = userDataStorage.load(uniqueId)
        if (userData != null) {
            return CloudUserImpl.Offline(this, userData.uniqueId, userData.minecraftProfile.username)
        }

        return null
    }

    override suspend fun user(username: String): CloudUser? {
        val player = playerService.player(username)
        if (player != null) {
            return CloudUserImpl.Online(this, player)
        }

        val userData = userDataStorage.load(username)
        if (userData != null) {
            return CloudUserImpl.Offline(this, userData.uniqueId, userData.minecraftProfile.username)
        }

        return null
    }

    override suspend fun exists(uniqueId: UUID): Boolean {
        return playerService.isOnline(uniqueId) || userDataStorage.exists(uniqueId)
    }

    override suspend fun exists(username: String): Boolean {
        return playerService.isOnline(username) || userDataStorage.exists(username)
    }

    suspend fun isOnline(uniqueId: UUID): Boolean {
        return playerService.isOnline(uniqueId)
    }
}
