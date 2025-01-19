package net.voxelpi.voxcloud.cloud.api.link.protocol.controllerbound

import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier

@PacketIdentifier("voxcloud", "message")
@JvmRecord
public data class ControllerBoundMessagePacket(
    val message: String,
) : ControllerBoundPacket
