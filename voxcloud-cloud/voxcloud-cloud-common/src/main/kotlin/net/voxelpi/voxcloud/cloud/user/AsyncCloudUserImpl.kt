package net.voxelpi.voxcloud.cloud.user

import net.voxelpi.mclib.api.profile.MinecraftIdentity
import net.voxelpi.mclib.api.profile.MinecraftProfile
import net.voxelpi.mclib.api.profile.MinecraftProfileSnapshot
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.NodeCloudBridge
import net.voxelpi.voxcloud.cloud.api.player.AsyncCloudPlayerService
import net.voxelpi.voxcloud.cloud.api.user.AsyncCloudUser
import net.voxelpi.voxcloud.cloud.api.user.state.CloudUserState
import net.voxelpi.voxcloud.cloud.api.user.state.MutableCloudUserState
import net.voxelpi.voxcloud.cloud.user.storage.CloudUserDataStorage

class AsyncCloudUserImpl(
    playerService: AsyncCloudPlayerService,
    dataStorage: CloudUserDataStorage,
    override val id: CloudId,
) : AsyncCloudUser {

    constructor(
        playerService: AsyncCloudPlayerService,
        dataStorage: CloudUserDataStorage,
        identity: MinecraftIdentity,
    ) : this(playerService, dataStorage, CloudId.Simple(identity.uniqueId, identity.username))

    override val entity: AsyncCloudUserEntity = AsyncCloudUserEntity(id, playerService, dataStorage)

    override val minecraftIdentity: MinecraftIdentity
        get() = MinecraftIdentity(uniqueId, name)

    override suspend fun minecraftProfile(): MinecraftProfile {
        // The profile provider already handles the case that the user is currently online.
        return NodeCloudBridge.cloud.minecraftProfileProvider.profile(uniqueId)?.profile
            ?: throw IllegalStateException("Minecraft profile not found for existing user")
    }

    override suspend fun minecraftProfileSnapshot(): MinecraftProfileSnapshot {
        // The profile provider already handles the case that the user is currently online.
        return NodeCloudBridge.cloud.minecraftProfileProvider.profile(uniqueId)
            ?: throw IllegalStateException("Minecraft profile snapshot not found for existing user")
    }

    override suspend fun userState(): CloudUserState {
        return MutableCloudUserState(entity.entityState().mutableCopy(), minecraftProfileSnapshot())
    }
}
