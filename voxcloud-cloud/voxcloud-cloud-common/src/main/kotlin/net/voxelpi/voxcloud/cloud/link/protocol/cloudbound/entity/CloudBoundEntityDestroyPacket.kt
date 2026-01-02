package net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.entity

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier
import net.voxelpi.voxcloud.cloud.api.link.protocol.cloudbound.CloudBoundPacket

@PacketIdentifier("voxcloud", "entity/destroy")
@JvmRecord
data class CloudBoundEntityDestroyPacket(
    val category: String,
    val id: CloudId,
) : CloudBoundPacket
