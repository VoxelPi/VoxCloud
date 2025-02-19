package net.voxelpi.voxcloud.cloud.link.protocol.cloudbound

import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier
import net.voxelpi.voxcloud.cloud.api.link.protocol.cloudbound.CloudBoundPacket
import java.util.UUID

@PacketIdentifier("audience", "clear_title")
class CloudBoundAdventureClearTitlePacket(
    val player: UUID,
) : CloudBoundPacket
