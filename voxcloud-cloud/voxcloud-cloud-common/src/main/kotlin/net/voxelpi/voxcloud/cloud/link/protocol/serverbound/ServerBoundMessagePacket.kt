package net.voxelpi.voxcloud.cloud.link.protocol.serverbound

import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier
import net.voxelpi.voxcloud.cloud.api.link.protocol.serverbound.ServerBoundPacket

@PacketIdentifier("voxcloud", "message")
@JvmRecord
data class ServerBoundMessagePacket(
    val message: String,
) : ServerBoundPacket
