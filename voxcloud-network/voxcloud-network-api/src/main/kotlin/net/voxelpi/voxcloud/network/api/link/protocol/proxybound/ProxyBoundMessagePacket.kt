package net.voxelpi.voxcloud.network.api.link.protocol.proxybound

import net.voxelpi.voxcloud.network.api.link.protocol.PacketIdentifier

@PacketIdentifier("voxcloud", "message")
@JvmRecord
data class ProxyBoundMessagePacket(
    val message: String,
) : ProxyBoundPacket
