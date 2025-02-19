package net.voxelpi.voxcloud.cloud.link.protocol.cloudbound

import net.kyori.adventure.text.Component
import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier
import net.voxelpi.voxcloud.cloud.api.link.protocol.cloudbound.CloudBoundPacket
import java.util.UUID

@PacketIdentifier("audience", "send_player_list_header_and_footer")
@JvmRecord
data class CloudBoundAdventureSendPlayerListHeaderAndFooterPacket(
    val player: UUID,
    val header: Component,
    val footer: Component,
) : CloudBoundPacket
