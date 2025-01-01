package net.voxelpi.voxcloud.cloud.api

import java.util.UUID

public sealed interface NetworkId {

    public val uniqueId: UUID

    public val name: String

    public val qualifier: String

    public companion object {

        public fun fromQualifier(qualifier: String): NetworkId {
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
    public data class Simple(
        override val uniqueId: UUID,
        override val name: String,
    ) : NetworkId {

        override val qualifier: String
            get() = "$name:$uniqueId"

        override fun toString(): String {
            return name
        }
    }

    public data class Indexed(
        override val uniqueId: UUID,
        public val base: String,
        public val index: Int,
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
