package net.voxelpi.voxcloud.cloud.link.protocol.serverbound

import net.kyori.adventure.text.Component
import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier
import net.voxelpi.voxcloud.cloud.api.link.protocol.serverbound.ServerBoundPacket
import java.util.UUID

@PacketIdentifier("audience", "send_title_subtitle")
@JvmRecord
data class ServerBoundAdventureSendTitleSubtitlePacket(
    val player: UUID,
    val subtitle: Component,
) : ServerBoundPacket
