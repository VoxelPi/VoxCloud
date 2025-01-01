package net.voxelpi.voxcloud.cloud.api.link.protocol.cloudbound

import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier

@PacketIdentifier("voxcloud", "message")
@JvmRecord
public data class CloudBoundMessagePacket(
    val message: String,
) : CloudBoundPacket
