package net.voxelpi.voxcloud.proxy.player

import io.lettuce.core.api.coroutines
import net.voxelpi.mclib.api.profile.MinecraftIdentity
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.cache.VoxCloudCacheKeys
import net.voxelpi.voxcloud.cloud.player.CloudPlayerServiceImpl
import net.voxelpi.voxcloud.proxy.api.player.ProxyCloudPlayerService
import java.util.UUID

abstract class ProxyCloudPlayerServiceImpl(
    protected val cloudCache: CloudCache,
) : ProxyCloudPlayerService, CloudPlayerServiceImpl {

    open fun init() {}

    open fun cleanup() {
        cloudCache.connection.sync().del(VoxCloudCacheKeys.PLAYERS)
    }

    protected suspend fun registerPlayerIdentityOnCloud(identity: MinecraftIdentity) {
        cloudCache.connection.coroutines().hset(VoxCloudCacheKeys.PLAYERS, identity.uniqueId.toString(), identity.username)
        cloudCache.connection.coroutines().set(VoxCloudCacheKeys.playerName(identity.uniqueId), identity.username)
    }

    protected suspend fun unregisterPlayerIdentityOnCloud(uniqueId: UUID) {
        cloudCache.connection.coroutines().hdel(VoxCloudCacheKeys.PLAYERS, uniqueId.toString())
        cloudCache.connection.coroutines().del(VoxCloudCacheKeys.playerName(uniqueId))
    }

    abstract override fun player(uniqueId: UUID): ProxyCloudPlayerImpl?

    abstract override fun player(username: String): ProxyCloudPlayerImpl?

    abstract override fun players(): Collection<ProxyCloudPlayerImpl>
}
