package net.voxelpi.voxcloud.server.paper.player

import kotlinx.coroutines.launch
import net.kyori.adventure.audience.Audience
import net.kyori.adventure.audience.ForwardingAudience
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket
import net.minecraft.server.level.ServerPlayer
import net.voxelpi.event.on
import net.voxelpi.event.post
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntitySubscription
import net.voxelpi.voxcloud.cloud.api.entity.event.CloudEntityStateEvents
import net.voxelpi.voxcloud.cloud.api.player.VoxCloudPermissions
import net.voxelpi.voxcloud.server.api.event.player.ServerTetherPlayerUpdateEvent
import net.voxelpi.voxcloud.server.paper.PaperServerContextImpl
import net.voxelpi.voxcloud.server.paper.PaperServerTetherImpl
import net.voxelpi.voxcloud.server.paper.api.player.PaperServerPlayer
import net.voxelpi.voxcloud.server.paper.util.entityEventFromPermissionLevel
import net.voxelpi.voxcloud.server.player.AbstractServerPlayerImpl
import org.bukkit.craftbukkit.entity.CraftPlayer
import org.bukkit.entity.Player
import java.util.UUID

class PaperServerPlayerImpl(
    private val tether: PaperServerTetherImpl,
    override val paperPlayer: Player,
    override val entity: CloudEntitySubscription,
) : PaperServerPlayer, AbstractServerPlayerImpl, ForwardingAudience.Single {

    override val uniqueId: UUID
        get() = paperPlayer.uniqueId

    override val name: String
        get() = paperPlayer.name

    val minecraftPlayer: ServerPlayer
        get() = (paperPlayer as CraftPlayer).handle

    override val server: PaperServerContextImpl
        get() = tether.server

    /**
     * Update the op permission level of the players client, by sending an entity event packet.
     * For more details about the packet see: https://minecraft.wiki/w/Minecraft_Wiki:Projects/wiki.vg_merge/Protocol#Entity_Event
     */
    fun updateClientPermissionLevel(level: Int = 4) {
        // Check if the player has the permission.
        if (!paperPlayer.hasPermission(VoxCloudPermissions.CLIENT_OP)) {
            return
        }

        // Using NMS, send a packet to update the permission level on the player's client.
        val minecraftPlayer = minecraftPlayer
        val packet = ClientboundEntityEventPacket(minecraftPlayer, entityEventFromPermissionLevel(level)) // Set op permission level to 4
        minecraftPlayer.connection.send(packet)

        // Using ProtocolLib, send a packet to update the permission level on the player's client.
        // val packet = PacketContainer(PacketType.Play.Server.ENTITY_STATUS)
        // packet.integers.write(0, handle.entityId)
        // packet.bytes.write(0, 28) // OP Level 4
        // ProtocolLibrary.getProtocolManager().sendServerPacket(handle, packet, false)
    }

    init {
        entity.on<CloudEntityStateEvents> {
            tether.coroutineScope.launch { tether.eventScope.post(ServerTetherPlayerUpdateEvent(this@PaperServerPlayerImpl)) }
        }
    }

    fun cleanup() {
        entity.close()
    }

    override fun audience(): Audience {
        return paperPlayer
    }
}
