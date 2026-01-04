package net.voxelpi.voxcloud.cloud.api.entity.event

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.CloudId

@JvmRecord
public data class CloudTagIndexRemoveEntityEvent(
    override val tag: Key,
    val removedEntity: CloudId,
) : CloudTagIndexEvent
