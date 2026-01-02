package net.voxelpi.voxcloud.cloud.api.entity.tag.state

import net.voxelpi.voxcloud.cloud.api.CloudId

@JvmRecord
public data class TagIndexSnapshot(
    val state: Set<CloudId>,
    val version: Long,
)
