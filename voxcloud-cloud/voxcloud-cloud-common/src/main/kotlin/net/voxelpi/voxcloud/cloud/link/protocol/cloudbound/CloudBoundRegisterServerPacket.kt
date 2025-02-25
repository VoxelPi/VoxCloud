package net.voxelpi.voxcloud.cloud.link.protocol.cloudbound

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier
import net.voxelpi.voxcloud.cloud.api.link.protocol.cloudbound.CloudBoundPacket

@PacketIdentifier("voxcloud", "server/register")
@JvmRecord
data class CloudBoundRegisterServerPacket(
    val serverId: CloudId,
) : CloudBoundPacket
