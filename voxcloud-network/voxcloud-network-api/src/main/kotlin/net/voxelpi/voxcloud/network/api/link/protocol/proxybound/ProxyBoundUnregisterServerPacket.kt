package net.voxelpi.voxcloud.network.api.link.protocol.proxybound

import net.voxelpi.voxcloud.network.api.NetworkId
import net.voxelpi.voxcloud.network.api.link.protocol.PacketIdentifier

@PacketIdentifier("voxcloud", "server/unregister")
@JvmRecord
data class ProxyBoundUnregisterServerPacket(
    val server: NetworkId,
) : ProxyBoundPacket
