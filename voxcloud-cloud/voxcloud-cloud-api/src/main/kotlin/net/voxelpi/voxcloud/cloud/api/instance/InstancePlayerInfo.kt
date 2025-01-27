package net.voxelpi.voxcloud.cloud.api.instance

import java.util.UUID

@JvmRecord
public data class InstancePlayerInfo(
    val uniqueId: UUID,
    val username: String,
)
