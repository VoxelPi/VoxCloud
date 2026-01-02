package net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.entity.tag

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier
import net.voxelpi.voxcloud.cloud.api.link.protocol.cloudbound.CloudBoundPacket

@PacketIdentifier("voxcloud", "entity/tag/remove")
@JvmRecord
data class CloudBoundEntityTagSetRemoveTagsPacket(
    val category: String,
    val id: CloudId,
    val removedTags: Set<Key>,
    val version: Long,
) : CloudBoundPacket
