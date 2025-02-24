package net.voxelpi.voxcloud.cloud.cache

import java.util.UUID

object VoxCloudCacheKeys {

    const val PLAYERS = "players"

    fun playerName(uniqueId: UUID): String {
        return "player:$uniqueId:name"
    }

    fun playerProperties(uniqueId: UUID): String {
        return "player:$uniqueId:properties"
    }

    fun playerTags(uniqueId: UUID): String {
        return "player:$uniqueId:tags"
    }
}
