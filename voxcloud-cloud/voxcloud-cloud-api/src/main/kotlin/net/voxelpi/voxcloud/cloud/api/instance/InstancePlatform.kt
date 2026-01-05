package net.voxelpi.voxcloud.cloud.api.instance

/**
 * The platform of a cloud instance.
 */
public sealed interface InstancePlatform {

    /**
     * The id of the platform.
     */
    public val id: String

    /**
     * The type of the platform.
     */
    public val type: InstancePlatformType

    /**
     * The platform of a cloud proxy instance.
     */
    public sealed interface Proxy : InstancePlatform {

        override val type: InstancePlatformType
            get() = InstancePlatformType.PROXY

        /**
         * The velocity cloud proxy instance platform.
         */
        public data object Velocity : Proxy {

            override val id: String = "velocity"
        }

        public companion object {

            /**
             * Returns the proxy instance platform with the given [id].
             * If no such platform exists, null is returned.
             */
            public fun fromId(id: String): Proxy? {
                return when (id) {
                    "velocity" -> Velocity
                    else -> null
                }
            }

            /**
             * Returns all existing proxy platforms.
             */
            public fun values(): Set<Proxy> {
                return setOf(
                    Velocity,
                )
            }
        }
    }

    /**
     * The platform of a cloud server instance.
     */
    public sealed interface Server : InstancePlatform {

        override val type: InstancePlatformType
            get() = InstancePlatformType.SERVER

        /**
         * The paper cloud server instance platform.
         */
        public data object Paper : Server {

            override val id: String = "paper"
        }

        /**
         * The fabric cloud server instance platform.
         */
        public data object Fabric : Server {

            override val id: String = "fabric"
        }

        public companion object {

            /**
             * Returns the server instance platform with the given [id].
             * If no such platform exists, null is returned.
             */
            public fun fromId(id: String): Server? {
                return when (id) {
                    "paper" -> Paper
                    "fabric" -> Fabric
                    else -> null
                }
            }

            /**
             * Returns all existing server platforms.
             */
            public fun values(): Set<Server> {
                return setOf(
                    Paper,
                    Fabric,
                )
            }
        }
    }

    public companion object {

        /**
         * Returns the instance platform with the given [id].
         * If no such platform exists, null is returned.
         */
        public fun fromId(id: String): InstancePlatform? {
            return when (id) {
                "velocity" -> Proxy.Velocity
                "paper" -> Server.Paper
                "fabric" -> Server.Fabric
                else -> null
            }
        }

        /**
         * Returns all existing instance platforms.
         */
        public fun values(): Set<InstancePlatform> {
            return setOf(
                Proxy.Velocity,
                Server.Paper,
                Server.Fabric,
            )
        }
    }
}
