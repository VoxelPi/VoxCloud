package net.voxelpi.voxcloud.network.api.link.protocol.cloudbound

import net.voxelpi.voxcloud.network.api.link.protocol.PacketIdentifier

@PacketIdentifier("voxcloud", "message")
@JvmRecord
data class CloudBoundMessagePacket(
    val message: String,
) : CloudBoundPacket
