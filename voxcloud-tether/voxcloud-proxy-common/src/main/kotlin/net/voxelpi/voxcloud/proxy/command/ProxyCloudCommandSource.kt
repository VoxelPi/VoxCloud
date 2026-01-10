package net.voxelpi.voxcloud.proxy.command

import net.kyori.adventure.audience.Audience
import net.kyori.adventure.audience.ForwardingAudience
import net.kyori.adventure.identity.Identified
import net.kyori.adventure.identity.Identity
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.minimessage.MiniMessage
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver
import net.voxelpi.voxcloud.proxy.player.AbstractProxyPlayerImpl

sealed interface ProxyCloudCommandSource<out S : Any, out P : AbstractProxyPlayerImpl> : Audience {

    val platformCommandSource: S

    /**
     * Sends a message with the MiniMessage format to this source.
     */
    fun sendRichMessage(message: String) {
        this.sendMessage(MiniMessage.miniMessage().deserialize(message))
    }

    /**
     * Sends a message with the MiniMessage format to this source.
     */
    fun sendRichMessage(message: String, vararg resolvers: TagResolver) {
        this.sendMessage(MiniMessage.miniMessage().deserialize(message, *resolvers))
    }

    /**
     * Sends a plain message to this source.
     */
    fun sendPlainMessage(message: String) {
        this.sendMessage(Component.text(message))
    }

    @JvmRecord
    data class Player<out S : Any, out P : AbstractProxyPlayerImpl>(
        override val platformCommandSource: S,
        val player: P,
    ) : ProxyCloudCommandSource<S, P>, ForwardingAudience.Single, Identified {

        override fun audience(): Audience {
            return player
        }

        override fun identity(): Identity {
            return player.identity()
        }
    }

    @JvmRecord
    data class System<out S : Any, out P : AbstractProxyPlayerImpl>(
        override val platformCommandSource: S,
        private val consoleAudience: Audience,
    ) : ProxyCloudCommandSource<S, P>, ForwardingAudience.Single {

        override fun audience(): Audience {
            return consoleAudience
        }
    }
}
