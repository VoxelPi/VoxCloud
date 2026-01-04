package net.voxelpi.voxcloud.cloud.api.entity.event

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.CloudId

@JvmRecord
public data class CloudTagIndexUpdateEntitiesEvent(
    override val tag: Key,
    val afterEntities: Set<CloudId>,
) : CloudTagIndexEvent
