package net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.entity

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier
import net.voxelpi.voxcloud.cloud.api.link.protocol.cloudbound.CloudBoundPacket

@PacketIdentifier("voxcloud", "entity/create")
@JvmRecord
data class CloudBoundEntityCreatePacket(
    val category: String,
    val identifiedCategory: Boolean,
    val id: CloudId,
) : CloudBoundPacket
