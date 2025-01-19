package net.voxelpi.voxcloud.cloud.link.protocol.controllerbound

import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier
import net.voxelpi.voxcloud.cloud.api.link.protocol.controllerbound.ControllerBoundPacket

@PacketIdentifier("voxcloud", "message")
@JvmRecord
data class ControllerBoundMessagePacket(
    val message: String,
) : ControllerBoundPacket
