package net.voxelpi.voxcloud.proxy.velocity.player

import com.velocitypowered.api.proxy.Player
import net.kyori.adventure.audience.Audience
import net.kyori.adventure.audience.ForwardingAudience
import net.kyori.adventure.bossbar.BossBar
import net.kyori.adventure.chat.ChatType
import net.kyori.adventure.chat.SignedMessage
import net.kyori.adventure.inventory.Book
import net.kyori.adventure.key.Key
import net.kyori.adventure.resource.ResourcePackRequest
import net.kyori.adventure.sound.Sound
import net.kyori.adventure.sound.SoundStop
import net.kyori.adventure.text.Component
import net.kyori.adventure.title.TitlePart
import net.voxelpi.voxcloud.cloud.adventure.CloudPlayerAudience
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.server.ServerTags
import net.voxelpi.voxcloud.cloud.api.link.CloudLink
import net.voxelpi.voxcloud.cloud.api.storage.property.MonitoredPropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.tag.MonitoredTagSet
import net.voxelpi.voxcloud.cloud.api.user.session.CloudUserSession
import net.voxelpi.voxcloud.proxy.api.instance.server.ProxyServer
import net.voxelpi.voxcloud.proxy.instance.server.ProxyServerImpl
import net.voxelpi.voxcloud.proxy.player.ProxyCloudPlayerImpl
import net.voxelpi.voxcloud.proxy.velocity.VelocityProxyTetherImpl
import net.voxelpi.voxcloud.proxy.velocity.api.VelocityProxyTether
import net.voxelpi.voxcloud.proxy.velocity.api.player.VelocityCloudPlayer
import net.voxelpi.voxcloud.proxy.velocity.server.VelocityServerAdapterImpl
import java.util.UUID
import kotlin.jvm.optionals.getOrNull

class VelocityCloudPlayerImpl(
    override val tether: VelocityProxyTetherImpl,
    val platformPlayer: Player,
    override val properties: MonitoredPropertyMap,
    override val tags: MonitoredTagSet,
    override val cloudLink: CloudLink,
    val session: CloudUserSession.Active,
) : ProxyCloudPlayerImpl(), VelocityCloudPlayer, ForwardingAudience.Single, CloudPlayerAudience {

    override val uniqueId: UUID
        get() = platformPlayer.uniqueId

    override val username: String
        get() = platformPlayer.username

    override val server: ProxyServerImpl?
        get() = platformPlayer.currentServer.getOrNull()?.let { tether.serverAdapterService.adapter(it.server).server }

    override val ping: Long
        get() = platformPlayer.ping

    override fun audience(): Audience {
        return platformPlayer
    }

    fun cleanup() {
        properties.cleanup()
        tags.cleanup()
    }

    override fun sendToServer(server: ProxyServer, silent: Boolean) {
        require(server is ProxyServerImpl)
        val adapter = (server.adapter ?: return) as VelocityServerAdapterImpl
        platformPlayer.createConnectionRequest(adapter.platformServer).fireAndForget()
        if (!silent) {
            tether.messageService.sendPlayerSendToServer(platformPlayer, server.id.name)
        }
    }

    override fun sendToServer(id: CloudId, silent: Boolean) {
        val server = VelocityProxyTether.get().instanceService.server(id) ?: return
        sendToServer(server, silent)
    }

    override fun sendToAnyServer(tags: Set<Key>, silent: Boolean) {
        val server = VelocityProxyTether.get().instanceService.findAnyServer(tags) ?: return
        sendToServer(server, silent)
    }

    override fun sendToAnyLobby(silent: Boolean) {
        // Check if the player is already on a lobby server.
        if (server?.tags?.contains(ServerTags.LOBBY) == true) {
            return
        }

        // Check if there is any open lobby server currently online.
        val server = tether.instanceService.findAnyServer(setOf(ServerTags.LOBBY, ServerTags.OPEN))
        if (server == null) {
            if (!silent) {
                tether.messageService.sendErrorNoLobbyFound(this)
            }
            return
        }

        // Send the player to an open lobby server.
        sendToServer(server, silent = true)
        if (!silent) {
            tether.messageService.sendHubSuccess(this)
        }
    }

    // region adventure

    override fun sendMessage(message: Component) {
        super<ForwardingAudience.Single>.sendMessage(message)
    }

    override fun sendMessage(message: Component, boundChatType: ChatType.Bound) {
        super<ForwardingAudience.Single>.sendMessage(message, boundChatType)
    }

    override fun sendMessage(signedMessage: SignedMessage, boundChatType: ChatType.Bound) {
        super<ForwardingAudience.Single>.sendMessage(signedMessage, boundChatType)
    }

    override fun deleteMessage(signature: SignedMessage.Signature) {
        super<ForwardingAudience.Single>.deleteMessage(signature)
    }

    override fun sendActionBar(message: Component) {
        super<ForwardingAudience.Single>.sendActionBar(message)
    }

    override fun sendPlayerListHeader(header: Component) {
        super<ForwardingAudience.Single>.sendPlayerListHeader(header)
    }

    override fun sendPlayerListFooter(footer: Component) {
        super<ForwardingAudience.Single>.sendPlayerListFooter(footer)
    }

    override fun sendPlayerListHeaderAndFooter(header: Component, footer: Component) {
        super<ForwardingAudience.Single>.sendPlayerListHeaderAndFooter(header, footer)
    }

    override fun <T : Any?> sendTitlePart(part: TitlePart<T?>, value: T & Any) {
        super<ForwardingAudience.Single>.sendTitlePart(part, value)
    }

    override fun clearTitle() {
        super<ForwardingAudience.Single>.clearTitle()
    }

    override fun resetTitle() {
        super<ForwardingAudience.Single>.resetTitle()
    }

    override fun showBossBar(bar: BossBar) {
        super<ForwardingAudience.Single>.showBossBar(bar)
    }

    override fun hideBossBar(bar: BossBar) {
        super<ForwardingAudience.Single>.hideBossBar(bar)
    }

    override fun playSound(sound: Sound) {
        super<CloudPlayerAudience>.playSound(sound)
    }

    override fun playSound(sound: Sound, x: Double, y: Double, z: Double) {
        super<CloudPlayerAudience>.playSound(sound, x, y, z)
    }

    override fun playSound(sound: Sound, emitter: Sound.Emitter) {
        super<CloudPlayerAudience>.playSound(sound, emitter)
    }

    override fun stopSound(stop: SoundStop) {
        super<CloudPlayerAudience>.stopSound(stop)
    }

    override fun openBook(book: Book) {
        super<CloudPlayerAudience>.openBook(book)
    }

    override fun sendResourcePacks(request: ResourcePackRequest) {
        super<ForwardingAudience.Single>.sendResourcePacks(request)
    }

    override fun removeResourcePacks(id: UUID, vararg others: UUID) {
        super<ForwardingAudience.Single>.removeResourcePacks(id, *others)
    }

    override fun clearResourcePacks() {
        super<ForwardingAudience.Single>.clearResourcePacks()
    }

    // endregion adventure
}
