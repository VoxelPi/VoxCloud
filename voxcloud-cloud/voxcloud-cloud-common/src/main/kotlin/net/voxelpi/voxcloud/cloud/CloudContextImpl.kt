package net.voxelpi.voxcloud.cloud

import kotlinx.coroutines.CoroutineScope
import net.voxelpi.voxcloud.cloud.api.CloudContext
import net.voxelpi.voxcloud.cloud.api.link.CloudLink
import net.voxelpi.voxcloud.cloud.api.vault.CloudVault
import net.voxelpi.voxcloud.cloud.cache.RedisCloudCache
import net.voxelpi.voxcloud.cloud.entity.CloudEntityServiceImpl
import net.voxelpi.voxcloud.cloud.instance.EntityCloudInstanceService
import net.voxelpi.voxcloud.cloud.player.EntityCloudPlayerService
import net.voxelpi.voxcloud.cloud.user.CloudUserServiceImpl
import net.voxelpi.voxcloud.cloud.user.data.CloudUserDataStorage
import net.voxelpi.voxcloud.cloud.user.profile.MinecraftProfileProviderImpl
import net.voxelpi.voxcloud.cloud.user.session.CloudUserSessionServiceImpl

class CloudContextImpl(
    cache: RedisCloudCache,
    link: CloudLink,
    vault: CloudVault,
    coroutineScope: CoroutineScope,
) : CloudContext {

    override val entityService: CloudEntityServiceImpl = CloudEntityServiceImpl(cache, link, coroutineScope)

    override val minecraftProfileProvider: MinecraftProfileProviderImpl = MinecraftProfileProviderImpl(vault)

    override val playerService: EntityCloudPlayerService = EntityCloudPlayerService(entityService)

    override val instanceService: EntityCloudInstanceService = EntityCloudInstanceService(entityService)

    val userDataStorage: CloudUserDataStorage = CloudUserDataStorage(vault, minecraftProfileProvider)

    override val userService: CloudUserServiceImpl = CloudUserServiceImpl(playerService, userDataStorage)

    override val userSessionService: CloudUserSessionServiceImpl = CloudUserSessionServiceImpl(vault)

    suspend fun init(): Result<Unit> = runCatching {
        // Initialize entity service
        entityService.init()

        // Load user sessions.
        userSessionService.createTables()

        // Load users.
        userDataStorage.init()
        userService.init()
    }

    fun cleanup() {
        userService.cleanup()
    }
}
