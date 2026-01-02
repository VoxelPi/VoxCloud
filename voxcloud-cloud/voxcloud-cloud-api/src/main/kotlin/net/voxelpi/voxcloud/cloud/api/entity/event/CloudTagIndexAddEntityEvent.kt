package net.voxelpi.voxcloud.cloud.api.entity.event

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.CloudId

@JvmRecord
public data class CloudTagIndexAddEntityEvent(
    override val tag: Key,
    val addedEntity: CloudId,
) : CloudTagIndexEvent
