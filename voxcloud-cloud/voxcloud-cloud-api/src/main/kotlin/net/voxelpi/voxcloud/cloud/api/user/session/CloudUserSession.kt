package net.voxelpi.voxcloud.cloud.api.user.session

import java.net.InetAddress
import java.net.InetSocketAddress
import java.time.Duration
import java.time.Instant

/**
 * A user session.
 * Starts when a player connects to a proxy of the cloud and ends when the player disconnects from that proxy.
 */
public sealed interface CloudUserSession {

    /**
     * The time when the session started.
     */
    public val begin: Instant

    /**
     * The remote address of the user.
     */
    public val remoteAddress: InetAddress

    /**
     * The duration of the session.
     */
    public val duration: Duration

    /**
     * A currently active user session.
     * This means that the player has not yet disconnected.
     */
    @JvmRecord
    public data class Active(
        override val begin: Instant,
        val remoteSocketAddress: InetSocketAddress,
    ) : CloudUserSession {
        override val remoteAddress: InetAddress
            get() = remoteSocketAddress.address

        override val duration: Duration
            get() = Duration.between(begin, Instant.now())

        public companion object {
            public fun create(remoteSocketAddress: InetSocketAddress): Active {
                return Active(Instant.now(), remoteSocketAddress)
            }
        }
    }

    /**
     * A fully recorded user session, that has already ended.
     * @property id The id of the session.
     * @property end The time when the session ended.
     */
    @JvmRecord
    public data class Recorded(
        val id: Long,
        override val begin: Instant,
        val end: Instant,
        override val remoteAddress: InetAddress,
    ) : CloudUserSession {

        override val duration: Duration
            get() = Duration.between(begin, end)
    }
}
