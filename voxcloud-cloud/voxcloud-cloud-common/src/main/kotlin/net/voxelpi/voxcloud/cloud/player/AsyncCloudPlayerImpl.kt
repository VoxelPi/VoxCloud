package net.voxelpi.voxcloud.cloud.player

import net.voxelpi.mclib.api.profile.MinecraftIdentity
import net.voxelpi.mclib.api.profile.MinecraftProfile
import net.voxelpi.voxcloud.cloud.CloudNodeImpl
import net.voxelpi.voxcloud.cloud.api.CloudNode
import net.voxelpi.voxcloud.cloud.api.player.AsyncCloudPlayer
import net.voxelpi.voxcloud.cloud.api.player.PlayerProperties
import net.voxelpi.voxcloud.cloud.api.user.CloudUser
import net.voxelpi.voxcloud.cloud.user.CloudUserImpl

interface AsyncCloudPlayerImpl : AsyncCloudPlayer {

    override val minecraftIdentity: MinecraftIdentity
        get() = MinecraftIdentity(uniqueId, username)

    override suspend fun minecraftProfile(): MinecraftProfile {
        return properties[PlayerProperties.MINECRAFT_PROFILE]!!
    }

    override fun user(): CloudUser {
        return CloudUserImpl((CloudNode.get() as CloudNodeImpl).cloudUserService, uniqueId, username)
    }
}
