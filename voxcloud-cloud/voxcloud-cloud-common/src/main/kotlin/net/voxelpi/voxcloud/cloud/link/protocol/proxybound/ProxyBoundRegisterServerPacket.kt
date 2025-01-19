package net.voxelpi.voxcloud.cloud.link.protocol.proxybound

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier
import net.voxelpi.voxcloud.cloud.api.link.protocol.proxybound.ProxyBoundPacket

@PacketIdentifier("voxcloud", "server/register")
@JvmRecord
data class ProxyBoundRegisterServerPacket(
    val server: CloudId,
    val port: Int,
) : ProxyBoundPacket
