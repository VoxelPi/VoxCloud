package net.voxelpi.voxcloud.cloud.api.link.protocol.proxybound

import net.voxelpi.voxcloud.cloud.api.NetworkId
import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier

@PacketIdentifier("voxcloud", "server/register")
@JvmRecord
public data class ProxyBoundRegisterServerPacket(
    val server: NetworkId,
    val port: Int,
) : ProxyBoundPacket
