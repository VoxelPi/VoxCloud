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
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlayerInfo
import net.voxelpi.voxcloud.cloud.api.instance.InstanceProperties
import net.voxelpi.voxcloud.cloud.api.storage.property.MutableSyncedPropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.tag.MonitoredTagSet
import net.voxelpi.voxcloud.server.fabric.FabricServerTetherImpl
import net.voxelpi.voxcloud.server.fabric.FabricServerTetherMod
import net.voxelpi.voxcloud.server.fabric.api.player.FabricTetherPlayerService
import net.voxelpi.voxcloud.server.fabric.extensions.minecraftProfile
import net.voxelpi.voxcloud.server.fabric.mixin.ServerLoginNetworkHandlerAccessor
import java.time.Instant
import java.util.UUID
import java.util.concurrent.CompletableFuture

class FabricTetherPlayerServiceImpl(
    private val tether: FabricServerTetherImpl,
    private val server: MinecraftServer,
) : FabricTetherPlayerService {

    override val maxPlayerCount: Int = server.maxPlayerCount

    /**
     * A map that stores data for players that are currently in the login-process.
     */
    private val preJoinPlayers: MutableMap<UUID, PreJoinPlayer> = mutableMapOf()

    /**
     * A map that stores all currently online tether players.
     */
    private val players: MutableMap<UUID, FabricTetherPlayerImpl> = mutableMapOf()

    init {
        ServerLoginConnectionEvents.QUERY_START.register { handler, server, sender, synchronizer ->
            val future = CompletableFuture<Unit>()
            synchronizer.waitFor(future)
            tether.coroutineScope.launch(Dispatchers.IO) {
                try {
                    val profile = (handler as ServerLoginNetworkHandlerAccessor).gameProfile().minecraftProfile()
                    val profileSnapshot = MinecraftProfileSnapshot(profile, Instant.now())
                    val uniqueId = profile.uniqueId
                    val properties = MutableSyncedPropertyMap.load(tether.cloudCache, "player:$uniqueId:properties")
                    val tags = MonitoredTagSet.load(tether.cloudCache, "player:$uniqueId:tags", false)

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
            val player = FabricTetherPlayerImpl(tether, minecraftPlayer, preJoinPlayer.properties, preJoinPlayer.tags)
            players[player.uniqueId] = player

            // Update instance data.
            tether.coroutineScope.launch(Dispatchers.IO) {
                delay(50)
                tether.instance.properties[InstanceProperties.PLAYERS] = server.playerManager.playerList.map { InstancePlayerInfo(it.uuid, it.gameProfile.name) }
            }
        }
        ServerPlayConnectionEvents.DISCONNECT.register { handler, server ->
            // Unregister the player.
            preJoinPlayers.remove(handler.player.uuid)?.cleanup()
            players.remove(handler.player.uuid)?.cleanup()

            // Update instance data.
            tether.coroutineScope.launch(Dispatchers.IO) {
                delay(50)
                tether.instance.properties[InstanceProperties.PLAYERS] = server.playerManager.playerList.map { InstancePlayerInfo(it.uuid, it.gameProfile.name) }
            }
        }
    }

    override fun player(uniqueId: UUID): FabricTetherPlayerImpl? {
        return players[uniqueId]
    }

    override fun player(username: String): FabricTetherPlayerImpl? {
        val minecraftPlayer = server.playerManager.getPlayer(username) ?: return null
        return players[minecraftPlayer.uuid]
    }

    fun player(minecraftPlayer: ServerPlayerEntity): FabricTetherPlayerImpl {
        return players[minecraftPlayer.uuid]!!
    }

    override fun players(): Collection<FabricTetherPlayerImpl> {
        return players.values
    }

    @JvmRecord
    private data class PreJoinPlayer(
        val uniqueId: UUID,
        val profile: MinecraftProfileSnapshot,
        val properties: MutableSyncedPropertyMap,
        val tags: MonitoredTagSet,
    ) {

        fun cleanup() {
            properties.cleanup()
        }
    }
}
