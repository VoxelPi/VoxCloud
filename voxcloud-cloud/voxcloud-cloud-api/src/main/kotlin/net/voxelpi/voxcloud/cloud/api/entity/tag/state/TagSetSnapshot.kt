package net.voxelpi.voxcloud.cloud.api.entity.tag.state

@JvmRecord
public data class TagSetSnapshot(
    val state: TagSetState,
    val version: Long,
)
