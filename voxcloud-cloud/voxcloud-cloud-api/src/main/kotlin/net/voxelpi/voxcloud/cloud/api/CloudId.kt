package net.voxelpi.voxcloud.cloud.api

import java.util.UUID
import java.util.regex.Pattern

/**
 * The id of a cloud node.
 */
public sealed interface CloudId {

    /**
     * A unique id identifying the node.
     */
    public val uniqueId: UUID

    /**
     * The name of the node.
     */
    public val name: String

    /**
     * The full qualifier of the node.
     */
    public val qualifier: String

    public companion object {

        /**
         * The pattern a cloud id name must match.
         */
        private val NAME_PATTERN: Pattern = Pattern.compile("[a-zA-Z0-9._-]+")

        /**
         * The name of the cloud node.
         */
        public const val CONTROLLER_NAME: String = "controller"

        /**
         * The name of the proxy node.
         */
        public const val PROXY_NAME: String = "proxy"

        /**
         * Creates a new simple cloud id with the given [uniqueId] and [name].
         */
        public fun create(name: String): Simple {
            return Simple(UUID.randomUUID(), name)
        }

        /**
         * Creates a new indexed cloud id with the given [uniqueId], [base] and [index].
         */
        public fun create(base: String, index: Int): Indexed {
            return Indexed(UUID.randomUUID(), base, index)
        }

        /**
         * Creates a new id for the controller node.
         */
        public fun createController(): CloudId {
            return Simple(UUID.randomUUID(), CONTROLLER_NAME)
        }

        /**
         * Creates a new id for the proxy node.
         */
        public fun createProxy(): CloudId {
            return Simple(UUID.randomUUID(), PROXY_NAME)
        }

        /**
         * Parses the given [name] and constructs a cloud id from it.
         */
        public fun fromName(name: String, uniqueID: UUID = UUID.randomUUID()): CloudId {
            if ('-' in name) {
                val separatorIndex = name.indexOfLast { it == '-' }
                val index = name.substring(separatorIndex + 1).toIntOrNull()
                if (index != null) {
                    return Indexed(uniqueID, name.substring(0, separatorIndex), index)
                }
            }
            return Simple(uniqueID, name)
        }

        /**
         * Parses the given [qualifier] and constructs a cloud id from it.
         */
        public fun fromQualifier(qualifier: String): CloudId {
            val parts = qualifier.split('/')
            if (parts.size != 2) {
                throw IllegalArgumentException("The string '$qualifier' is not a valid identifier. (Missing uniqueId).")
            }
            val name = parts[0]
            val uniqueId = UUID.fromString(parts[1])

            return fromName(name, uniqueId)
        }

        /**
         * Creates a cloud id with the given [uniqueId] and [username].
         */
        public fun simple(uniqueId: UUID, username: String): CloudId {
            return Simple(uniqueId, username)
        }
    }

    /**
     * A cloud id that only consists of a name and a unique id.
     */
    @JvmRecord
    public data class Simple(
        override val uniqueId: UUID,
        override val name: String,
    ) : CloudId {

        init {
            require(NAME_PATTERN.matcher(name).matches()) { "'$name' is not a valid cloud id, as it contains invalid characters." }
            if ('-' in name) {
                val separatorIndex = name.indexOfLast { it == '-' }
                val index = name.substring(separatorIndex + 1).toIntOrNull()
                require(index == null) { "'$name' is not a valid cloud id, as it contains an index." }
            }
        }

        override val qualifier: String
            get() = "${name}/$uniqueId"

        override fun toString(): String {
            return name
        }
    }

    /**
     * A cloud id that is indexed.
     * @property base The base name.
     * @property index The index.
     */
    public data class Indexed(
        override val uniqueId: UUID,
        public val base: String,
        public val index: Int,
    ) : CloudId {

        init {
            require(NAME_PATTERN.matcher(name).matches()) { "'$name' is not a valid cloud id." }
        }

        override val name: String
            get() = "$base-$index"

        override val qualifier: String
            get() = "$base-${index}/$uniqueId"

        override fun toString(): String {
            return name
        }
    }
}
