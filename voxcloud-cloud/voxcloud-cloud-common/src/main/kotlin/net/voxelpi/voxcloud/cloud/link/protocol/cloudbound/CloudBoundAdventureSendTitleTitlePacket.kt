package net.voxelpi.voxcloud.cloud.link.protocol.cloudbound

import net.kyori.adventure.text.Component
import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier
import net.voxelpi.voxcloud.cloud.api.link.protocol.cloudbound.CloudBoundPacket
import java.util.UUID

@PacketIdentifier("audience", "send_title_title")
@JvmRecord
data class CloudBoundAdventureSendTitleTitlePacket(
    val player: UUID,
    val title: Component,
) : CloudBoundPacket
