package net.voxelpi.voxcloud.cloud.api.link.protocol.proxybound

import net.voxelpi.voxcloud.cloud.api.NetworkId
import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier

@PacketIdentifier("voxcloud", "server/unregister")
@JvmRecord
public data class ProxyBoundUnregisterServerPacket(
    val server: NetworkId,
) : ProxyBoundPacket
