package net.voxelpi.voxcloud.cloud.link.protocol.serverbound

import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier
import net.voxelpi.voxcloud.cloud.api.link.protocol.serverbound.ServerBoundPacket
import java.util.UUID

@PacketIdentifier("audience", "clear_title")
class ServerBoundAdventureClearTitlePacket(
    val player: UUID,
) : ServerBoundPacket
