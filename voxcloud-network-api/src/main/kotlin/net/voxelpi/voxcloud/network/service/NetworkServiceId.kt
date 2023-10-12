package net.voxelpi.voxcloud.network.service

import java.util.UUID

data class NetworkServiceId(
    val uniqueId: UUID,
    val taskName: String,
    val taskServiceId: Int,
) {

    val name: String
        get() = "$taskName#$taskServiceId"

    override fun toString(): String {
        return name
    }
}
