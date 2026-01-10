package net.voxelpi.voxcloud.cloud.api.player

import net.kyori.adventure.identity.Identity
import net.voxelpi.mclib.api.profile.MinecraftIdentity
import net.voxelpi.mclib.api.profile.MinecraftProfile
import net.voxelpi.mclib.api.profile.MinecraftProfileSnapshot
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.AsyncCloudEntityView
import net.voxelpi.voxcloud.cloud.api.player.state.CloudPlayerState
import net.voxelpi.voxcloud.cloud.api.user.CloudUserView
import net.voxelpi.voxcloud.cloud.api.user.state.CloudUserState
import java.time.Duration
import java.time.Instant

public interface CloudPlayerView : CloudUserView {

    override fun minecraftProfileSnapshot(): MinecraftProfileSnapshot {
        val loginTime = properties[PlayerProperties.SESSION]?.begin ?: Instant.now()
        return MinecraftProfileSnapshot(minecraftProfile, loginTime)
    }

    /**
     * The id of the proxy the player is currently on.
     */
    public val proxyId: CloudId

    /**
     * The id of the server the player is currently on.
     */
    public val serverId: CloudId?

    /**
     * The total play time of the player, include the current active session.
     */
    public fun playTime(): Duration

    /**
     * The first time the player has been on the network.
     */
    public fun firstOnline(): Instant

    /**
     * Returns a copy of the players current state.
     */
    public fun playerState(): CloudPlayerState

    override fun identity(): Identity {
        return Identity.identity(uniqueId)
    }

    /**
     * Returns an async api instance of this cloud player view.
     */
    override fun async(): AsyncCloudPlayerView {
        return AsyncAdapter(this)
    }

    private class AsyncAdapter(
        val player: CloudPlayerView,
    ) : AsyncCloudPlayerView {

        override val entity: AsyncCloudEntityView
            get() = player.entity.async()

        override val minecraftIdentity: MinecraftIdentity
            get() = player.minecraftIdentity

        override suspend fun minecraftProfile(): MinecraftProfile {
            return player.minecraftProfile
        }

        override suspend fun proxyId(): CloudId {
            return player.proxyId
        }

        override suspend fun serverId(): CloudId? {
            return player.serverId
        }

        override suspend fun playTime(): Duration {
            return player.playTime()
        }

        override suspend fun firstOnline(): Instant {
            return player.firstOnline()
        }

        override suspend fun playerState(): CloudPlayerState {
            return player.playerState()
        }

        override suspend fun userState(): CloudUserState {
            return player.userState()
        }
    }
}
