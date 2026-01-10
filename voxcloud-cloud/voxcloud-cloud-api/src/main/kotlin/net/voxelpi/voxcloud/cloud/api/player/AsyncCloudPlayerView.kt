package net.voxelpi.voxcloud.cloud.api.player

import net.kyori.adventure.identity.Identity
import net.voxelpi.mclib.api.profile.MinecraftProfileSnapshot
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.player.state.CloudPlayerState
import net.voxelpi.voxcloud.cloud.api.user.AsyncCloudUserView
import java.time.Duration
import java.time.Instant

public interface AsyncCloudPlayerView : AsyncCloudUserView {

    override suspend fun minecraftProfileSnapshot(): MinecraftProfileSnapshot {
        return MinecraftProfileSnapshot(minecraftProfile(), Instant.now())
    }

    /**
     * The id of the proxy the player is currently on.
     */
    public suspend fun proxyId(): CloudId

    /**
     * The id of the server the player is currently on.
     */
    public suspend fun serverId(): CloudId?

    /**
     * The total play time of the player, include the current active session.
     */
    public suspend fun playTime(): Duration

    /**
     * The first time the player has been on the network.
     */
    public suspend fun firstOnline(): Instant

    /**
     * Returns a copy of the players current state.
     */
    public suspend fun playerState(): CloudPlayerState

    override fun identity(): Identity {
        return Identity.identity(uniqueId)
    }
}
