package net.voxelpi.voxcloud.server.paper.player

import com.comphenix.protocol.PacketType
import com.comphenix.protocol.ProtocolLibrary
import com.comphenix.protocol.events.PacketAdapter
import com.comphenix.protocol.events.PacketEvent
import com.destroystokyo.paper.event.player.PlayerConnectionCloseEvent
import kotlinx.coroutines.runBlocking
import net.kyori.adventure.identity.Identified
import net.kyori.adventure.text.Component
import net.voxelpi.mclib.api.profile.MinecraftProfileSnapshot
import net.voxelpi.mclib.server.paper.api.extension.minecraftProfile
import net.voxelpi.mclib.server.paper.api.extension.runAsync
import net.voxelpi.mclib.server.paper.api.util.bukkitRunnable
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategories
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityService
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntitySubscription
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlayerInfo
import net.voxelpi.voxcloud.cloud.api.instance.server.ServerProperties
import net.voxelpi.voxcloud.cloud.api.player.VoxCloudPermissions
import net.voxelpi.voxcloud.server.paper.PaperServerTetherImpl
import net.voxelpi.voxcloud.server.paper.api.player.PaperServerPlayerService
import net.voxelpi.voxcloud.server.paper.util.entityEventFromPermissionLevel
import net.voxelpi.voxcloud.server.player.AbstractServerPlayerServiceImpl
import org.bukkit.entity.Player
import org.bukkit.event.Event
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.AsyncPlayerPreLoginEvent
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.plugin.java.JavaPlugin
import java.time.Instant
import java.util.UUID

class PaperServerPlayerServiceImpl(
    private val tether: PaperServerTetherImpl,
    private val plugin: JavaPlugin,
    entityService: CloudEntityService,
) : AbstractServerPlayerServiceImpl<PaperServerPlayerImpl>(entityService), PaperServerPlayerService<PaperServerPlayerImpl>, Listener {

    /**
     * A map that stores data for server players that are currently in the login-process.
     */
    private val inLoginServerPlayers: MutableMap<UUID, PreJoinPlayer> = mutableMapOf()

    /**
     * A map that stores all currently online server players.
     */
    private val players: MutableMap<UUID, PaperServerPlayerImpl> = mutableMapOf()

    init {
        plugin.server.pluginManager.registerEvents(this, plugin)
        registerClientOPPermissionLevelListener()
    }

    override val maxServerPlayerCount: Int
        get() = plugin.server.maxPlayers

    override fun isOnline(uniqueId: UUID): Boolean {
        return plugin.server.getPlayer(uniqueId) != null
    }

    override fun isOnline(username: String): Boolean {
        return plugin.server.getPlayerExact(username) != null
    }

    override fun player(uniqueId: UUID): PaperServerPlayerImpl? {
        return players[uniqueId]
    }

    override fun player(username: String): PaperServerPlayerImpl? {
        val paperPlayer = plugin.server.getPlayerExact(username) ?: return null
        return players[paperPlayer.uniqueId]
    }

    override fun player(identity: Identified): PaperServerPlayerImpl? {
        return players[identity.identity().uuid()]
    }

    override fun player(paperPlayer: Player): PaperServerPlayerImpl {
        return players[paperPlayer.uniqueId]!!
    }

    override fun players(): Collection<PaperServerPlayerImpl> {
        return players.values
    }

    @EventHandler
    fun handle(event: AsyncPlayerPreLoginEvent) {
        // We are allowed to block the async thread to load player data.
        runBlocking {
            try {
                val uniqueId = event.uniqueId
                val profile = MinecraftProfileSnapshot(event.playerProfile.minecraftProfile(), Instant.now())
                val id = CloudId.Simple(uniqueId, event.playerProfile.name!!)

                // Load the cloud entity of the player, which was created by the proxy when the player connected to it.
                val entity = entityService.subscribeToEntity(CloudEntityCategories.PLAYER, id).getOrElse {
                    plugin.slF4JLogger.error("Unable to load cloud entity for player ${id.name} (${id.uniqueId})", it)
                    throw IllegalStateException("Unable to load cloud entity for player ${id.name} (${id.uniqueId})", it)
                } ?: throw IllegalStateException("Unable to find cloud entity for player ${id.name} (${id.uniqueId})")

                val player = PreJoinPlayer(uniqueId, profile, entity)
                inLoginServerPlayers.put(uniqueId, player)
            } catch (exception: Exception) {
                tether.logger.error("Failed to load cloud data of player ${event.name} (${event.uniqueId})", exception)
                event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, Component.text("Failed to load cloud data."))
            }
        }
    }

    @EventHandler
    fun handle(event: PlayerJoinEvent) {
        val paperPlayer = event.player

        // Load the player data.
        val preJoinPlayer = inLoginServerPlayers.remove(event.player.uniqueId) ?: run {
            event.player.kick(Component.text("Missing prefetched player data."))
            return
        }

        // Register the player.
        val player = PaperServerPlayerImpl(tether, paperPlayer, preJoinPlayer.entity)
        players[player.uniqueId] = player

        // Update instance data.
        bukkitRunnable {
            runBlocking {
                tether.instance.properties.modify {
                    this[ServerProperties.PLAYERS] = plugin.server.onlinePlayers.map { InstancePlayerInfo(it.uniqueId, it.name) }
                    this[ServerProperties.PLAYER_COUNT] = plugin.server.onlinePlayers.size
                }
            }
        }.runTaskAsynchronously(plugin)

        // Update player client permission level.
        bukkitRunnable {
            if (paperPlayer.isOnline) {
                player(paperPlayer).updateClientPermissionLevel()
            }
        }.runTaskLater(plugin, 10L)
    }

    @EventHandler
    fun handle(event: PlayerQuitEvent) {
        // Unregister the player.
        players.remove(event.player.uniqueId)?.cleanup()

        // Update instance data.
        bukkitRunnable {
            runBlocking {
                tether.instance.properties.modify {
                    this[ServerProperties.PLAYERS] = plugin.server.onlinePlayers.map { InstancePlayerInfo(it.uniqueId, it.name) }
                    this[ServerProperties.PLAYER_COUNT] = plugin.server.onlinePlayers.size
                }
            }
        }.runTaskAsynchronously(plugin)
    }

    @EventHandler
    fun handle(event: PlayerConnectionCloseEvent) {
        // Unregister the player.
        inLoginServerPlayers.remove(event.playerUniqueId)?.cleanup()
    }

    private fun registerClientOPPermissionLevelListener() {
        ProtocolLibrary.getProtocolManager().addPacketListener(
            object : PacketAdapter(plugin, PacketType.Play.Server.ENTITY_STATUS) {
                override fun onPacketSending(event: PacketEvent) {
                    // Only handle valid players
                    if (event.isPlayerTemporary) {
                        return
                    }

                    // Get the packet.
                    val packet = event.packet

                    // Dont change information about other players.
                    val entityId = packet.integers.read(0)
                    if (event.player.entityId != entityId) {
                        return
                    }

                    // Only handle permission level events.
                    val status = packet.bytes.read(0)
                    if (status < entityEventFromPermissionLevel(0) || status > entityEventFromPermissionLevel(4)) {
                        return
                    }

                    // Check if the player has the required permission.
                    if (!event.player.hasPermission(VoxCloudPermissions.CLIENT_OP)) {
                        return
                    }

                    // Modify the packet to set the op permission level on the client to 4.
                    packet.bytes.write(0, entityEventFromPermissionLevel(4))
                }
            }
        )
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

    private fun <T : Event> T.runAsynchronously(plugin: JavaPlugin, action: suspend () -> Unit) {
        if (isAsynchronous) {
            runBlocking { action() }
        } else {
            plugin.runAsync {
                action()
            }
        }
    }
}
