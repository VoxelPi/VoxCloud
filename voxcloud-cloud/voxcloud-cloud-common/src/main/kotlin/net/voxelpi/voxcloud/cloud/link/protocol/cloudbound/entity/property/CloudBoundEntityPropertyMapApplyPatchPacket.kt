package net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.entity.property

import com.google.gson.JsonElement
import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier
import net.voxelpi.voxcloud.cloud.api.link.protocol.cloudbound.CloudBoundPacket

@PacketIdentifier("voxcloud", "entity/property/patch")
@JvmRecord
data class CloudBoundEntityPropertyMapApplyPatchPacket(
    val category: String,
    val id: CloudId,
    val patchData: Map<Key, JsonElement>,
    val patchRemovedKeys: Set<Key>,
    val version: Long,
) : CloudBoundPacket
