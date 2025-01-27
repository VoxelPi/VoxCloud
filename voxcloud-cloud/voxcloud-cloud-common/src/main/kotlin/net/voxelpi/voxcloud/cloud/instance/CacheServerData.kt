package net.voxelpi.voxcloud.cloud.instance

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.InstanceLifecycleState
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlayerInfo

@JvmRecord
data class CacheServerData(
    val id: CloudId,
    val players: List<InstancePlayerInfo>,
    val tags: Set<Key>,
    val properties: Map<Key, String>,
    val maxPlayers: Int,
    val lifecycleState: InstanceLifecycleState,
)
