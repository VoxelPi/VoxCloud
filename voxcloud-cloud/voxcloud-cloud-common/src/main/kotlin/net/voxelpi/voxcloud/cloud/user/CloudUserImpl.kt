package net.voxelpi.voxcloud.cloud.user

import net.voxelpi.mclib.api.profile.MinecraftProfileSnapshot
import net.voxelpi.voxcloud.cloud.api.CloudNode
import net.voxelpi.voxcloud.cloud.api.player.AsyncCloudPlayer
import net.voxelpi.voxcloud.cloud.api.storage.property.PropertyMapView
import net.voxelpi.voxcloud.cloud.api.storage.tag.TagSetView
import net.voxelpi.voxcloud.cloud.api.user.CloudUser
import net.voxelpi.voxcloud.cloud.api.user.data.CloudUserData
import java.util.UUID

class CloudUserImpl(
    val userService: CloudUserServiceImpl,
    override val uniqueId: UUID,
    override val username: String,
) : CloudUser {

    constructor(userServiceImpl: CloudUserServiceImpl, player: AsyncCloudPlayer) : this(userServiceImpl, player.uniqueId, player.username)

    constructor(userServiceImpl: CloudUserServiceImpl, data: CloudUserData) : this(userServiceImpl, data.uniqueId, data.minecraftProfile.username)

    override suspend fun minecraftProfile(): MinecraftProfileSnapshot {
        return CloudNode.get().minecraftProfileProvider.profile(uniqueId)!!
    }

    override suspend fun properties(): PropertyMapView {
        return userService.userProperties(uniqueId)!!
    }

    override suspend fun tags(): TagSetView {
        return userService.userTags(uniqueId)!!
    }

    override fun isOnline(): Boolean {
        return userService.isOnline(uniqueId)
    }
}
