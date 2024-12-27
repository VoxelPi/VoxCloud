package net.voxelpi.voxcloud.network.api.link.protocol.serverbound

import net.voxelpi.voxcloud.network.api.link.protocol.PacketIdentifier

@PacketIdentifier("voxcloud", "message")
@JvmRecord
data class ServerBoundMessagePacket(
    val message: String,
) : ServerBoundPacket
