package net.voxelpi.voxcloud.cloud.api.player

import net.kyori.adventure.audience.Audience
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.minimessage.MiniMessage
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver
import net.voxelpi.voxcloud.cloud.api.instance.proxy.CloudProxy
import net.voxelpi.voxcloud.cloud.api.instance.server.CloudServer
import net.voxelpi.voxcloud.cloud.api.user.CloudUser

public interface CloudPlayer : CloudUser, Audience {

    /**
     * The proxy the player is currently on.
     */
    public val proxy: CloudProxy

    /**
     * The server the player is currently on.
     */
    public val server: CloudServer?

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
}
