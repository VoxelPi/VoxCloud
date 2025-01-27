package net.voxelpi.voxcloud.server.paper.player

import com.comphenix.protocol.PacketType
import com.comphenix.protocol.ProtocolLibrary
import com.comphenix.protocol.events.PacketAdapter
import com.comphenix.protocol.events.PacketEvent
import kotlinx.coroutines.runBlocking
import net.voxelpi.mclib.server.paper.api.util.bukkitRunnable
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlayerInfo
import net.voxelpi.voxcloud.cloud.api.instance.InstanceProperties
import net.voxelpi.voxcloud.cloud.api.player.VoxCloudPermissions
import net.voxelpi.voxcloud.server.paper.PaperServerTetherImpl
import net.voxelpi.voxcloud.server.paper.api.player.PaperPlayerService
import net.voxelpi.voxcloud.server.paper.util.entityEventFromPermissionLevel
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.plugin.Plugin
import java.util.UUID

class PaperPlayerServiceImpl(
    private val tether: PaperServerTetherImpl,
    private val plugin: Plugin,
) : PaperPlayerService, Listener {

    init {
        plugin.server.pluginManager.registerEvents(this, plugin)
        registerClientOPPermissionLevelListener()
    }

    override val maxPlayerCount: Int
        get() = plugin.server.maxPlayers

    override fun player(uniqueId: UUID): PaperPlayerImpl? {
        val paperPlayer = plugin.server.getPlayer(uniqueId) ?: return null
        return PaperPlayerImpl(paperPlayer)
    }

    override fun player(username: String): PaperPlayerImpl? {
        val paperPlayer = plugin.server.getPlayerExact(username) ?: return null
        return PaperPlayerImpl(paperPlayer)
    }

    override fun player(paperPlayer: Player): PaperPlayerImpl {
        return PaperPlayerImpl(paperPlayer)
    }

    override fun players(): Collection<PaperPlayerImpl> {
        return Bukkit.getOnlinePlayers().map(this::player)
    }

    @EventHandler
    fun handle(event: PlayerJoinEvent) {
        val player = event.player

        bukkitRunnable {
            runBlocking {
                tether.instance.properties[InstanceProperties.PLAYERS] = plugin.server.onlinePlayers.map { InstancePlayerInfo(it.uniqueId, it.name) }
            }
        }.runTaskAsynchronously(plugin)

        bukkitRunnable {
            if (player.isOnline) {
                player(player).updateClientPermissionLevel()
            }
        }.runTaskLater(plugin, 10L)
    }

    @EventHandler
    fun handle(event: PlayerQuitEvent) {
        bukkitRunnable {
            runBlocking {
                tether.instance.properties[InstanceProperties.PLAYERS] = plugin.server.onlinePlayers.map { InstancePlayerInfo(it.uniqueId, it.name) }
            }
        }.runTaskAsynchronously(plugin)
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
}
