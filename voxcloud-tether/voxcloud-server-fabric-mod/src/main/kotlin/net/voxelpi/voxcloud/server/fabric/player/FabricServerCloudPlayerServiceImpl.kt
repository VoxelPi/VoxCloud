package net.voxelpi.voxcloud.server.fabric.player

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import net.fabricmc.fabric.api.networking.v1.ServerLoginConnectionEvents
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents
import net.kyori.adventure.text.Component
import net.minecraft.server.MinecraftServer
import net.minecraft.server.network.ServerPlayerEntity
import net.voxelpi.mclib.api.profile.MinecraftProfileSnapshot
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlayerInfo
import net.voxelpi.voxcloud.cloud.api.instance.server.ServerProperties
import net.voxelpi.voxcloud.cloud.api.storage.property.MonitoredPropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.tag.MonitoredTagSet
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
    cloudCache: CloudCache,
) : ServerCloudPlayerServiceImpl(cloudCache, tether.coroutineScope), FabricServerCloudPlayerService {

    override val maxServerPlayerCount: Int = server.playerManager.maxPlayerCount

    /**
     * A map that stores data for players that are currently in the login-process.
     */
    private val preJoinPlayers: MutableMap<UUID, PreJoinPlayer> = mutableMapOf()

    /**
     * A map that stores all currently online tether players.
     */
    private val players: MutableMap<UUID, FabricServerPlayerImpl> = mutableMapOf()

    init {
        ServerLoginConnectionEvents.QUERY_START.register { handler, server, sender, synchronizer ->
            val future = CompletableFuture<Unit>()
            synchronizer.waitFor(future)
            tether.coroutineScope.launch(Dispatchers.IO) {
                try {
                    val profile = (handler as ServerLoginNetworkHandlerAccessor).gameProfile().minecraftProfile()
                    val profileSnapshot = MinecraftProfileSnapshot(profile, Instant.now())
                    val uniqueId = profile.uniqueId
                    val properties = MonitoredPropertyMap.load(tether.cloudCache, "player:$uniqueId:properties")
                    val tags = MonitoredTagSet.load(tether.cloudCache, "player", CloudId.Simple(uniqueId, profile.username), unwatchOnDelete = false)

                    val player = PreJoinPlayer(uniqueId, profileSnapshot, properties, tags)
                    preJoinPlayers.put(uniqueId, player)
                } catch (exception: Exception) {
                    tether.logger.error("Failed to load cloud data of player ${handler.connectionInfo}", exception)
                    handler.disconnect(FabricServerTetherMod.adventure.asNative(Component.text("Failed to load cloud data.")))
                }
                future.complete(Unit)
            }
        }
        ServerPlayConnectionEvents.JOIN.register { handler, sender, server ->
            val minecraftPlayer = handler.player

            // Load the player data.
            val preJoinPlayer = preJoinPlayers.remove(minecraftPlayer.uuid) ?: run {
                handler.disconnect(FabricServerTetherMod.adventure.asNative(Component.text("Missing prefetched player data.")))
                return@register
            }

            // Register the player.
            val player = FabricServerPlayerImpl(tether, minecraftPlayer, preJoinPlayer.properties, preJoinPlayer.tags)
            players[player.uniqueId] = player

            // Update instance data.
            tether.coroutineScope.launch(Dispatchers.IO) {
                delay(50)
                tether.instance.properties.modify {
                    this[ServerProperties.PLAYERS] = server.playerManager.playerList.map { InstancePlayerInfo(it.uuid, it.gameProfile.name) }
                    this[ServerProperties.PLAYER_COUNT] = server.playerManager.currentPlayerCount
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
                    this[ServerProperties.PLAYERS] = server.playerManager.playerList.map { InstancePlayerInfo(it.uuid, it.gameProfile.name) }
                    this[ServerProperties.PLAYER_COUNT] = server.playerManager.currentPlayerCount
                }
            }
        }
    }

    override fun isOnThisServer(uniqueId: UUID): Boolean {
        return server.playerManager.getPlayer(uniqueId) != null
    }

    override fun isOnThisServer(username: String): Boolean {
        return server.playerManager.getPlayer(username) != null
    }

    override fun serverPlayer(uniqueId: UUID): FabricServerPlayerImpl? {
        return players[uniqueId]
    }

    override fun serverPlayer(username: String): FabricServerPlayerImpl? {
        val minecraftPlayer = server.playerManager.getPlayer(username) ?: return null
        return players[minecraftPlayer.uuid]
    }

    override fun serverPlayer(minecraftPlayer: ServerPlayerEntity): FabricServerPlayerImpl {
        return players[minecraftPlayer.uuid]!!
    }

    override fun serverPlayers(): Collection<FabricServerPlayerImpl> {
        return players.values
    }

    @JvmRecord
    private data class PreJoinPlayer(
        val uniqueId: UUID,
        val profile: MinecraftProfileSnapshot,
        val properties: MonitoredPropertyMap,
        val tags: MonitoredTagSet,
    ) {

        fun cleanup() {
            properties.cleanup()
        }
    }
}
