package net.voxelpi.voxcloud.cloud.api.link.protocol.proxybound

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier

@PacketIdentifier("voxcloud", "server/register")
@JvmRecord
public data class ProxyBoundRegisterServerPacket(
    val server: CloudId,
    val port: Int,
) : ProxyBoundPacket
