package net.voxelpi.voxcloud.cloud.api.entity.property.state

@JvmRecord
public data class PropertyMapSnapshot(
    val state: PropertyMapState,
    val version: Long,
)
