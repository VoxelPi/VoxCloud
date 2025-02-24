package net.voxelpi.voxcloud.server.player

import io.lettuce.core.api.coroutines
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import net.voxelpi.mclib.api.profile.MinecraftIdentity
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.cache.VoxCloudCacheKeys
import net.voxelpi.voxcloud.server.api.player.ServerCloudPlayerService
import java.util.UUID

abstract class ServerCloudPlayerServiceImpl(
    protected val cache: CloudCache,
    protected val coroutineScope: CoroutineScope,
) : ServerCloudPlayerService {

    protected val onlinePlayers: MutableList<MinecraftIdentity> = mutableListOf()

    open fun init() {
        cache.watchKey(VoxCloudCacheKeys.PLAYERS) { event ->
            coroutineScope.launch {
                updateOnlinePlayerCache()
            }
        }
        runBlocking {
            updateOnlinePlayerCache()
        }
    }

    private suspend fun updateOnlinePlayerCache() {
        onlinePlayers.clear()
        onlinePlayers.addAll(
            cache.connection.coroutines().hgetall(VoxCloudCacheKeys.PLAYERS).toList().map {
                MinecraftIdentity(UUID.fromString(it.key), it.value)
            }
        )
    }

    open fun cleanup() {
        cache.unwatchKey(VoxCloudCacheKeys.PLAYERS)
    }

    override fun isOnline(uniqueId: UUID): Boolean {
        // Check if a player with that UUID is on this server.
        if (isOnThisServer(uniqueId)) {
            return true
        }

        // Check if a player with that UUID is on some other server in the cloud.
        return onlinePlayers.any { it.uniqueId == uniqueId }
    }

    override fun isOnline(username: String): Boolean {
        // Check if a player with that name is on this server.
        if (isOnThisServer(username)) {
            return true
        }

        // Check if a player with that name is on some other server in the cloud.
        return onlinePlayers.any { it.username == username }
    }

    override suspend fun player(uniqueId: UUID): ServerCloudPlayerImpl? {
        // Check if a player with that UUID is on this server.
        val serverPlayer = serverPlayer(uniqueId)
        if (serverPlayer != null) {
            return ServerCloudPlayerImpl.Local(serverPlayer)
        }

        // Check if a player with that UUID is on some other server in the cloud.
        val minecraftIdentity = onlinePlayers.find { it.uniqueId == uniqueId }
        if (minecraftIdentity != null) {
            return ServerCloudPlayerImpl.Remote(minecraftIdentity.uniqueId, minecraftIdentity.username, cache)
        }

        return null
    }

    override suspend fun player(username: String): ServerCloudPlayerImpl? {
        // Check if a player with that UUID is on this server.
        val serverPlayer = serverPlayer(username)
        if (serverPlayer != null) {
            return ServerCloudPlayerImpl.Local(serverPlayer)
        }

        // Check if a player with that UUID is on some other server in the cloud.
        val minecraftIdentity = onlinePlayers.find { it.username == username }
        if (minecraftIdentity != null) {
            return ServerCloudPlayerImpl.Remote(minecraftIdentity.uniqueId, minecraftIdentity.username, cache)
        }

        return null
    }

    override fun playerIdentities(): Collection<MinecraftIdentity> {
        return onlinePlayers
    }

    abstract override fun serverPlayer(uniqueId: UUID): ServerPlayerImpl?

    abstract override fun serverPlayer(username: String): ServerPlayerImpl?

    abstract override fun serverPlayers(): Collection<ServerPlayerImpl>
}
