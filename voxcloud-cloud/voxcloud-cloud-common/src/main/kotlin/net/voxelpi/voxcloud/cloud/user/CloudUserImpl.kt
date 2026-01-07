package net.voxelpi.voxcloud.cloud.user

import net.voxelpi.mclib.api.profile.MinecraftProfileSnapshot
import net.voxelpi.voxcloud.cloud.api.NodeCloudBridge
import net.voxelpi.voxcloud.cloud.api.entity.property.PropertyMapView
import net.voxelpi.voxcloud.cloud.api.entity.tag.TagSetView
import net.voxelpi.voxcloud.cloud.api.player.AsyncCloudPlayer
import net.voxelpi.voxcloud.cloud.api.user.CloudUser
import net.voxelpi.voxcloud.cloud.api.user.data.CloudUserData
import java.util.UUID

class CloudUserImpl(
    val userService: CloudUserServiceImpl,
    override val uniqueId: UUID,
    override val username: String,
) : CloudUser {

    constructor(userServiceImpl: CloudUserServiceImpl, player: AsyncCloudPlayer) : this(userServiceImpl, player.uniqueId, player.name)

    constructor(userServiceImpl: CloudUserServiceImpl, data: CloudUserData) : this(userServiceImpl, data.uniqueId, data.minecraftProfile.username)

    override suspend fun minecraftProfile(): MinecraftProfileSnapshot {
        return NodeCloudBridge.cloud.minecraftProfileProvider.profile(uniqueId)!!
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
