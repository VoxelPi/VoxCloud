package net.voxelpi.voxcloud.cloud.link.protocol.proxybound

import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier
import net.voxelpi.voxcloud.cloud.api.link.protocol.proxybound.ProxyBoundPacket

@PacketIdentifier("voxcloud", "message")
@JvmRecord
data class ProxyBoundMessagePacket(
    val message: String,
) : ProxyBoundPacket
