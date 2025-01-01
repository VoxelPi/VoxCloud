package net.voxelpi.voxcloud.cloud.api.link.protocol.proxybound

import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier

@PacketIdentifier("voxcloud", "message")
@JvmRecord
public data class ProxyBoundMessagePacket(
    val message: String,
) : ProxyBoundPacket
