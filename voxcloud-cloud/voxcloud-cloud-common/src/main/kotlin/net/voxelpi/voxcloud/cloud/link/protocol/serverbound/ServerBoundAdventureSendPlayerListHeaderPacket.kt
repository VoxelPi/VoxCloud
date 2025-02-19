package net.voxelpi.voxcloud.cloud.link.protocol.serverbound

import net.kyori.adventure.text.Component
import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier
import net.voxelpi.voxcloud.cloud.api.link.protocol.serverbound.ServerBoundPacket
import java.util.UUID

@PacketIdentifier("audience", "send_player_list_header")
@JvmRecord
data class ServerBoundAdventureSendPlayerListHeaderPacket(
    val player: UUID,
    val header: Component,
) : ServerBoundPacket
