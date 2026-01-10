package net.voxelpi.voxcloud.cloud.api.player

import net.kyori.adventure.audience.Audience
import net.kyori.adventure.key.Key
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.minimessage.MiniMessage
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.wrapper.AsyncCloudEntityWrapper
import net.voxelpi.voxcloud.cloud.api.user.AsyncCloudUser

/**
 * Async API for A player that is currently online on the cloud network.
 */
public interface AsyncCloudPlayer : AsyncCloudPlayerView, AsyncCloudUser, Audience, AsyncCloudEntityWrapper {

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
}
