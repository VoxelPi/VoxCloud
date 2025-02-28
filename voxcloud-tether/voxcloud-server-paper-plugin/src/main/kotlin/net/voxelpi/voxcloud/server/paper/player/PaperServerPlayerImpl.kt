package net.voxelpi.voxcloud.server.paper.player

import kotlinx.coroutines.launch
import net.kyori.adventure.audience.Audience
import net.kyori.adventure.audience.ForwardingAudience
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket
import net.minecraft.server.level.ServerPlayer
import net.voxelpi.event.post
import net.voxelpi.voxcloud.cloud.api.instance.proxy.CloudProxy
import net.voxelpi.voxcloud.cloud.api.instance.server.CloudServer
import net.voxelpi.voxcloud.cloud.api.player.VoxCloudPermissions
import net.voxelpi.voxcloud.cloud.api.storage.property.MonitoredPropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.tag.MonitoredTagSet
import net.voxelpi.voxcloud.server.api.event.player.ServerTetherPlayerUpdateEvent
import net.voxelpi.voxcloud.server.paper.PaperServerTetherImpl
import net.voxelpi.voxcloud.server.paper.api.player.PaperServerPlayer
import net.voxelpi.voxcloud.server.paper.util.entityEventFromPermissionLevel
import net.voxelpi.voxcloud.server.player.ServerPlayerImpl
import org.bukkit.craftbukkit.entity.CraftPlayer
import org.bukkit.entity.Player
import java.util.UUID

class PaperServerPlayerImpl(
    private val tether: PaperServerTetherImpl,
    override val platformPlayer: Player,
    override val properties: MonitoredPropertyMap,
    override val tags: MonitoredTagSet,
) : PaperServerPlayer, ServerPlayerImpl, ForwardingAudience.Single {

    override val uniqueId: UUID
        get() = platformPlayer.uniqueId

    override val username: String
        get() = platformPlayer.name

    override val proxy: CloudProxy
        get() = TODO("Not yet implemented")

    override val server: CloudServer?
        get() = tether.instance

    val minecraftPlayer: ServerPlayer
        get() = (platformPlayer as CraftPlayer).handle

    /**
     * Update the op permission level of the players client, by sending an entity event packet.
     * For more details about the packet see: https://minecraft.wiki/w/Minecraft_Wiki:Projects/wiki.vg_merge/Protocol#Entity_Event
     */
    fun updateClientPermissionLevel(level: Int = 4) {
        // Check if the player has the permission.
        if (!platformPlayer.hasPermission(VoxCloudPermissions.CLIENT_OP)) {
            return
        }

        // Using NMS, send a packet to update the permission level on the player's client.
        val minecraftPlayer = minecraftPlayer
        val packet = ClientboundEntityEventPacket(minecraftPlayer, entityEventFromPermissionLevel(level)) // Set op permission level to 4
        minecraftPlayer.connection.sendPacket(packet)

        // Using ProtocolLib, send a packet to update the permission level on the player's client.
        // val packet = PacketContainer(PacketType.Play.Server.ENTITY_STATUS)
        // packet.integers.write(0, handle.entityId)
        // packet.bytes.write(0, 28) // OP Level 4
        // ProtocolLibrary.getProtocolManager().sendServerPacket(handle, packet, false)
    }

    init {
        properties.onUpdate = {
            tether.coroutineScope.launch { tether.eventScope.post(ServerTetherPlayerUpdateEvent(this@PaperServerPlayerImpl)) }
        }
        tags.onUpdate = {
            tether.coroutineScope.launch { tether.eventScope.post(ServerTetherPlayerUpdateEvent(this@PaperServerPlayerImpl)) }
        }
    }

    fun cleanup() {
        properties.cleanup()
        tags.cleanup()
    }

    override fun audience(): Audience {
        return platformPlayer
    }
}
