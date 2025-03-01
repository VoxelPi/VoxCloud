package net.voxelpi.voxcloud.cloud.link.protocol.proxybound

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier
import net.voxelpi.voxcloud.cloud.api.link.protocol.proxybound.ProxyBoundPacket

@PacketIdentifier("voxcloud", "server/register_multiple")
@JvmRecord
data class ProxyBoundRegisterMultipleServersPacket(
    val servers: List<Pair<CloudId, Int>>,
) : ProxyBoundPacket
