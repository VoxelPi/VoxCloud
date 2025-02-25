package net.voxelpi.voxcloud.cloud.link.protocol.controllerbound

import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier
import net.voxelpi.voxcloud.cloud.api.link.protocol.controllerbound.ControllerBoundPacket
import java.util.UUID

@PacketIdentifier("voxcloud", "player_join")
@JvmRecord
data class ControllerBoundPlayerJoinPacket(
    val uniqueId: UUID,
    val username: String,
) : ControllerBoundPacket
