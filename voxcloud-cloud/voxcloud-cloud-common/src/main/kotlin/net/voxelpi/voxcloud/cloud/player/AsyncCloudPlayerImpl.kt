package net.voxelpi.voxcloud.cloud.player

import net.voxelpi.mclib.api.profile.MinecraftIdentity
import net.voxelpi.voxcloud.cloud.api.player.AsyncCloudPlayer

interface AsyncCloudPlayerImpl : AsyncCloudPlayer {

    override val minecraftIdentity: MinecraftIdentity
        get() = MinecraftIdentity(uniqueId, username)
}
