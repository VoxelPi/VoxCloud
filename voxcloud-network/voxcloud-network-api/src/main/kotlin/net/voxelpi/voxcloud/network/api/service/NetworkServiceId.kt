package net.voxelpi.voxcloud.network.api.service

import java.util.UUID

sealed interface NetworkServiceId {

    val uniqueId: UUID

    val name: String

    @JvmRecord
    data class Simple(
        override val uniqueId: UUID,
        override val name: String,
    ) : NetworkServiceId {

        override fun toString(): String {
            return name
        }
    }

    data class Indexed(
        override val uniqueId: UUID,
        val templateId: String,
        val templateServiceIndex: Int,
    ) : NetworkServiceId {

        override val name: String
            get() = "$templateId#$templateServiceIndex"

        override fun toString(): String {
            return name
        }
    }
}
