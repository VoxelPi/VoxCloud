package net.voxelpi.voxcloud.cloud.api.util

@JvmRecord
public data class Change<T>(
    val from: T,
    val to: T,
)
