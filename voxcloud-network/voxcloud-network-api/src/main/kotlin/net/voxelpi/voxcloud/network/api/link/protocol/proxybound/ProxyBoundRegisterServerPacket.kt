package net.voxelpi.voxcloud.network.api.link.protocol.proxybound

import net.voxelpi.voxcloud.network.api.NetworkId
import net.voxelpi.voxcloud.network.api.link.protocol.PacketIdentifier

@PacketIdentifier("voxcloud", "server/register")
@JvmRecord
data class ProxyBoundRegisterServerPacket(
    val server: NetworkId,
    val port: Int,
) : ProxyBoundPacket
