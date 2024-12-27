package net.voxelpi.voxcloud.network.api

import java.util.UUID

sealed interface NetworkId {

    val uniqueId: UUID

    val name: String

    val qualifier: String

    companion object {

        fun fromQualifier(qualifier: String): NetworkId {
            val parts = qualifier.split(":")
            if (parts.size != 2) {
                throw IllegalArgumentException("The string '$qualifier' is not a valid identifier")
            }
            val name = parts[0]
            val uniqueId = UUID.fromString(parts[1])

            if ('#' in name) {
                val nameParts = name.split("#")
                if (nameParts.size != 2) {
                    throw IllegalArgumentException("The string '$qualifier' is not a valid identifier")
                }
                val base = nameParts[0]
                val index = nameParts[1].toInt()

                return Indexed(uniqueId, base, index)
            } else {
                return Simple(uniqueId, name)
            }
        }
    }

    @JvmRecord
    data class Simple(
        override val uniqueId: UUID,
        override val name: String,
    ) : NetworkId {

        override val qualifier: String
            get() = "$name:$uniqueId"

        override fun toString(): String {
            return name
        }
    }

    data class Indexed(
        override val uniqueId: UUID,
        val base: String,
        val index: Int,
    ) : NetworkId {

        override val name: String
            get() = "$base#$index"

        override val qualifier: String
            get() = "$base#$index:$uniqueId"

        override fun toString(): String {
            return name
        }
    }
}
