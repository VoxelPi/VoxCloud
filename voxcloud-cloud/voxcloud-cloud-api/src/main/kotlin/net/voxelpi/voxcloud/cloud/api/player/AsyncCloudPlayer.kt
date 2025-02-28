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
import net.voxelpi.voxcloud.cloud.api.storage.property.AsyncPropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.tag.AsyncTagSet
import net.voxelpi.voxcloud.cloud.api.user.CloudUser
import java.time.Duration
import java.time.Instant
import java.util.UUID

/**
 * Async API for A player that is currently online on the cloud network.
 */
public interface AsyncCloudPlayer : Audience, Identified {

    /**
     * The unique id of the player.
     */
    public val uniqueId: UUID

    /**
     * The username of the player.
     */
    public val username: String

    /**
     * The cloud id of the player.
     */
    public val id: CloudId

    /**
     * The [MinecraftIdentity] of the player.
     */
    public val minecraftIdentity: MinecraftIdentity

    /**
     * The [MinecraftProfile] of the player.
     */
    public suspend fun minecraftProfile(): MinecraftProfile

    /**
     * The property map of the player.
     */
    public val properties: AsyncPropertyMap

    /**
     * The tag set of the player.
     */
    public val tags: AsyncTagSet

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
     * Gets the [CloudUser] of this player.
     */
    public fun user(): CloudUser

    override fun identity(): Identity {
        return Identity.identity(uniqueId)
    }
}
