package net.voxelpi.voxcloud.cloud.api.link.protocol.serverbound

import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier

@PacketIdentifier("voxcloud", "message")
@JvmRecord
public data class ServerBoundMessagePacket(
    val message: String,
) : ServerBoundPacket
