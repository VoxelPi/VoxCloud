package net.voxelpi.voxcloud.cloud.link.protocol.cloudbound

import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier
import net.voxelpi.voxcloud.cloud.api.link.protocol.cloudbound.CloudBoundPacket
import java.util.UUID

@PacketIdentifier("audience", "reset_title")
class CloudBoundAdventureResetTitlePacket(
    val player: UUID,
) : CloudBoundPacket
