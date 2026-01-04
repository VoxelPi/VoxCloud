package net.voxelpi.voxcloud.server.fabric.player

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import net.fabricmc.fabric.api.networking.v1.ServerLoginConnectionEvents
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents
import net.kyori.adventure.text.Component
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer
import net.voxelpi.mclib.api.profile.MinecraftProfileSnapshot
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategories
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityService
import net.voxelpi.voxcloud.cloud.api.entity.monitor.CloudEntitySubscription
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlayerInfo
import net.voxelpi.voxcloud.cloud.api.instance.server.ServerProperties
import net.voxelpi.voxcloud.server.fabric.FabricServerTetherImpl
import net.voxelpi.voxcloud.server.fabric.FabricServerTetherMod
import net.voxelpi.voxcloud.server.fabric.api.player.FabricServerCloudPlayerService
import net.voxelpi.voxcloud.server.fabric.extensions.minecraftProfile
import net.voxelpi.voxcloud.server.fabric.mixin.ServerLoginNetworkHandlerAccessor
import net.voxelpi.voxcloud.server.player.ServerCloudPlayerServiceImpl
import java.time.Instant
import java.util.UUID
import java.util.concurrent.CompletableFuture

class FabricServerCloudPlayerServiceImpl(
    private val tether: FabricServerTetherImpl,
    private val server: MinecraftServer,
    entityService: CloudEntityService,
    cloudCache: CloudCache,
) : ServerCloudPlayerServiceImpl(cloudCache, entityService, tether.coroutineScope), FabricServerCloudPlayerService {

    override val maxServerPlayerCount: Int
        get() = server.maxPlayers

    /**
     * A map that stores data for players that are currently in the login-process.
     */
    private val preJoinPlayers: MutableMap<UUID, PreJoinPlayer> = mutableMapOf()

    /**
     * A map that stores all currently online tether players.
     */
    private val players: MutableMap<UUID, FabricServerPlayerImpl> = mutableMapOf()

    init {
        ServerLoginConnectionEvents.QUERY_START.register { handler, _, _, synchronizer ->
            val future = CompletableFuture<Unit>()
            synchronizer.waitFor(future)
            tether.coroutineScope.launch(Dispatchers.IO) {
                try {
                    val profile = (handler as ServerLoginNetworkHandlerAccessor).gameProfile().minecraftProfile()
                    val profileSnapshot = MinecraftProfileSnapshot(profile, Instant.now())
                    val uniqueId = profile.uniqueId
                    val id = CloudId.Simple(uniqueId, profile.username)

                    // Load the cloud entity of the player, which was created by the proxy when the player connected to it.
                    val entity = entityService.subscribeToEntity(CloudEntityCategories.PLAYER, id).getOrElse {
                        FabricServerTetherMod.logger.error("Unable to load cloud entity for player ${id.name} (${id.uniqueId})", it)
                        throw IllegalStateException("Unable to load cloud entity for player ${id.name} (${id.uniqueId})", it)
                    } ?: throw IllegalStateException("Unable to find cloud entity for player ${id.name} (${id.uniqueId})")

                    val player = PreJoinPlayer(uniqueId, profileSnapshot, entity)
                    preJoinPlayers[uniqueId] = player
                } catch (exception: Exception) {
                    tether.logger.error("Failed to load cloud data of player ${handler.userName}", exception)
                    handler.disconnect(FabricServerTetherMod.adventure.asNative(Component.text("Failed to load cloud data.")))
                }
                future.complete(Unit)
            }
        }
        ServerPlayConnectionEvents.JOIN.register { handler, _, server ->
            val minecraftPlayer = handler.player

            // Load the player data.
            val preJoinPlayer = preJoinPlayers.remove(minecraftPlayer.uuid) ?: run {
                handler.disconnect(FabricServerTetherMod.adventure.asNative(Component.text("Missing prefetched player data.")))
                return@register
            }

            // Register the player.
            val player = FabricServerPlayerImpl(tether, minecraftPlayer, preJoinPlayer.entity)
            players[player.uniqueId] = player

            // Update instance data.
            tether.coroutineScope.launch(Dispatchers.IO) {
                delay(50)
                tether.instance.properties.modify {
                    this[ServerProperties.PLAYERS] = server.playerList.players.map { InstancePlayerInfo(it.uuid, it.gameProfile.name) }
                    this[ServerProperties.PLAYER_COUNT] = server.playerCount
                }
            }
        }
        ServerPlayConnectionEvents.DISCONNECT.register { handler, server ->
            // Unregister the player.
            preJoinPlayers.remove(handler.player.uuid)?.cleanup()
            players.remove(handler.player.uuid)?.cleanup()

            // Update instance data.
            tether.coroutineScope.launch(Dispatchers.IO) {
                delay(50)
                tether.instance.properties.modify {
                    this[ServerProperties.PLAYERS] = server.playerList.players.map { InstancePlayerInfo(it.uuid, it.gameProfile.name) }
                    this[ServerProperties.PLAYER_COUNT] = server.playerCount
                }
            }
        }
    }

    override fun isOnThisServer(uniqueId: UUID): Boolean {
        return server.playerList.getPlayer(uniqueId) != null
    }

    override fun isOnThisServer(username: String): Boolean {
        return server.playerList.getPlayer(username) != null
    }

    override fun serverPlayer(uniqueId: UUID): FabricServerPlayerImpl? {
        return players[uniqueId]
    }

    override fun serverPlayer(username: String): FabricServerPlayerImpl? {
        val minecraftPlayer = server.playerList.getPlayer(username) ?: return null
        return players[minecraftPlayer.uuid]
    }

    override fun serverPlayer(minecraftPlayer: ServerPlayer): FabricServerPlayerImpl {
        return players[minecraftPlayer.uuid]!!
    }

    override fun serverPlayers(): Collection<FabricServerPlayerImpl> {
        return players.values
    }

    @JvmRecord
    private data class PreJoinPlayer(
        val uniqueId: UUID,
        val profile: MinecraftProfileSnapshot,
        val entity: CloudEntitySubscription,
    ) {

        fun cleanup() {
            entity.close()
        }
    }
}
