package net.voxelpi.voxcloud.cloud.api.player

import net.kyori.adventure.audience.Audience
import net.kyori.adventure.identity.Identified
import net.kyori.adventure.identity.Identity
import net.kyori.adventure.key.Key
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.minimessage.MiniMessage
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver
import net.voxelpi.mclib.api.profile.MinecraftIdentity
import net.voxelpi.mclib.api.profile.MinecraftProfile
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.AsyncCloudEntity
import net.voxelpi.voxcloud.cloud.api.entity.wrapper.CloudEntityWrapper
import net.voxelpi.voxcloud.cloud.api.user.CloudUser
import java.time.Duration
import java.time.Instant

/**
 * A player that is currently online on the cloud network.
 */
public interface CloudPlayer : Audience, Identified, CloudEntityWrapper {

    /**
     * The [MinecraftIdentity] of the player.
     */
    public val minecraftIdentity: MinecraftIdentity

    /**
     * The [MinecraftProfile] of the player.
     */
    public val minecraftProfile: MinecraftProfile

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
     * Sends a message with the MiniMessage format to this source.
     */
    public fun sendRichMessage(message: String) {
        this.sendMessage(MiniMessage.miniMessage().deserialize(message))
    }

    /**
     * Sends a message with the MiniMessage format to this source.
     */
    public fun sendRichMessage(message: String, vararg resolvers: TagResolver) {
        this.sendMessage(MiniMessage.miniMessage().deserialize(message, *resolvers))
    }

    /**
     * Sends a plain message to this source.
     */
    public fun sendPlainMessage(message: String) {
        this.sendMessage(Component.text(message))
    }

    /**
     * Sends the player to the server with the given [id].
     */
    public fun sendToServer(id: CloudId, silent: Boolean = false)

    /**
     * Sends the player to any server that has the given [tags].
     */
    public fun sendToAnyServer(tags: Set<Key>, silent: Boolean = false)

    /**
     * Sends the player to any lobby server.
     * If the player is already on a lobby server, nothing happens.
     */
    public fun sendToAnyLobby(silent: Boolean = false)

    /**
     * Gets the [CloudUser] of this player.
     */
    public fun user(): CloudUser

    override fun identity(): Identity {
        return Identity.identity(uniqueId)
    }

    /**
     * Returns an async api instance of this cloud player.
     */
    override fun async(): AsyncCloudPlayer {
        return AsyncAdapter(this)
    }

    private class AsyncAdapter(
        val player: CloudPlayer,
    ) : AsyncCloudPlayer {

        override val entity: AsyncCloudEntity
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

        override fun sendToServer(id: CloudId, silent: Boolean) {
            return player.sendToServer(id, silent)
        }

        override fun sendToAnyServer(tags: Set<Key>, silent: Boolean) {
            return player.sendToAnyServer(tags, silent)
        }

        override fun user(): CloudUser {
            return player.user()
        }
    }
}
