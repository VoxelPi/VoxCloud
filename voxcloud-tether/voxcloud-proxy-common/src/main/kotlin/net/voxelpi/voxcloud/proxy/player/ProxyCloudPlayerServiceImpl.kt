package net.voxelpi.voxcloud.proxy.player

import io.lettuce.core.api.coroutines
import net.voxelpi.mclib.api.profile.MinecraftIdentity
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.link.CloudLink
import net.voxelpi.voxcloud.cloud.cache.VoxCloudCacheKeys
import net.voxelpi.voxcloud.cloud.link.protocol.controllerbound.ControllerBoundPlayerJoinPacket
import net.voxelpi.voxcloud.cloud.link.protocol.controllerbound.ControllerBoundPlayerQuitPacket
import net.voxelpi.voxcloud.cloud.player.CloudPlayerServiceImpl
import net.voxelpi.voxcloud.proxy.api.player.ProxyCloudPlayerService
import java.util.UUID

abstract class ProxyCloudPlayerServiceImpl(
    protected val cloudCache: CloudCache,
    protected val cloudLink: CloudLink,
) : ProxyCloudPlayerService, CloudPlayerServiceImpl {

    open fun init() {}

    open fun cleanup() {
        cloudCache.connection.sync().del(VoxCloudCacheKeys.PLAYERS)
    }

    protected suspend fun registerPlayerIdentityOnCloud(identity: MinecraftIdentity) {
        cloudCache.connection.coroutines().hset(VoxCloudCacheKeys.PLAYERS, identity.uniqueId.toString(), identity.username)
        cloudLink.sendPacketToController(ControllerBoundPlayerJoinPacket(identity.uniqueId, identity.username))
    }

    protected suspend fun unregisterPlayerIdentityOnCloud(uniqueId: UUID, username: String) {
        cloudCache.connection.coroutines().hdel(VoxCloudCacheKeys.PLAYERS, uniqueId.toString())
        cloudLink.sendPacketToController(ControllerBoundPlayerQuitPacket(uniqueId, username))
    }

    abstract override fun player(uniqueId: UUID): ProxyCloudPlayerImpl?

    abstract override fun player(username: String): ProxyCloudPlayerImpl?

    abstract override fun players(): Collection<ProxyCloudPlayerImpl>
}
