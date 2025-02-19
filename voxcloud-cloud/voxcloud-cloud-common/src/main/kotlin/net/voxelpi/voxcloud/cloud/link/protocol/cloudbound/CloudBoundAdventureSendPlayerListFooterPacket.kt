package net.voxelpi.voxcloud.cloud.link.protocol.cloudbound

import net.kyori.adventure.text.Component
import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier
import net.voxelpi.voxcloud.cloud.api.link.protocol.cloudbound.CloudBoundPacket
import java.util.UUID

@PacketIdentifier("audience", "send_player_list_footer")
@JvmRecord
data class CloudBoundAdventureSendPlayerListFooterPacket(
    val player: UUID,
    val footer: Component,
) : CloudBoundPacket
