package net.voxelpi.voxcloud.cloud.adventure

import net.kyori.adventure.audience.Audience
import net.kyori.adventure.bossbar.BossBar
import net.kyori.adventure.chat.ChatType
import net.kyori.adventure.chat.SignedMessage
import net.kyori.adventure.identity.Identified
import net.kyori.adventure.inventory.Book
import net.kyori.adventure.resource.ResourcePackRequest
import net.kyori.adventure.sound.Sound
import net.kyori.adventure.sound.SoundStop
import net.kyori.adventure.text.Component
import net.kyori.adventure.title.Title
import net.kyori.adventure.title.TitlePart
import net.voxelpi.voxcloud.cloud.api.link.CloudLink
import net.voxelpi.voxcloud.cloud.link.protocol.serverbound.ServerBoundAdventureClearTitlePacket
import net.voxelpi.voxcloud.cloud.link.protocol.serverbound.ServerBoundAdventureDeleteMessagePacket
import net.voxelpi.voxcloud.cloud.link.protocol.serverbound.ServerBoundAdventureOpenBookPacket
import net.voxelpi.voxcloud.cloud.link.protocol.serverbound.ServerBoundAdventurePlaySoundAtPacket
import net.voxelpi.voxcloud.cloud.link.protocol.serverbound.ServerBoundAdventurePlaySoundPacket
import net.voxelpi.voxcloud.cloud.link.protocol.serverbound.ServerBoundAdventureResetTitlePacket
import net.voxelpi.voxcloud.cloud.link.protocol.serverbound.ServerBoundAdventureSendActionBarPacket
import net.voxelpi.voxcloud.cloud.link.protocol.serverbound.ServerBoundAdventureSendMessagePacket
import net.voxelpi.voxcloud.cloud.link.protocol.serverbound.ServerBoundAdventureSendPlayerListFooterPacket
import net.voxelpi.voxcloud.cloud.link.protocol.serverbound.ServerBoundAdventureSendPlayerListHeaderAndFooterPacket
import net.voxelpi.voxcloud.cloud.link.protocol.serverbound.ServerBoundAdventureSendPlayerListHeaderPacket
import net.voxelpi.voxcloud.cloud.link.protocol.serverbound.ServerBoundAdventureSendTitlePacket
import net.voxelpi.voxcloud.cloud.link.protocol.serverbound.ServerBoundAdventureSendTitleSubtitlePacket
import net.voxelpi.voxcloud.cloud.link.protocol.serverbound.ServerBoundAdventureSendTitleTimesPacket
import net.voxelpi.voxcloud.cloud.link.protocol.serverbound.ServerBoundAdventureSendTitleTitlePacket
import net.voxelpi.voxcloud.cloud.link.protocol.serverbound.ServerBoundAdventureStopSoundPacket
import java.util.UUID

/**
 * An audience implementation that forwards the actions to the server of the cloud the player is currently online.
 */
interface CloudPlayerAudience : Audience, Identified {

    val cloudLink: CloudLink

    override fun sendMessage(message: Component) {
        cloudLink.sendPacketToServers(ServerBoundAdventureSendMessagePacket(identity().uuid(), message))
    }

    override fun sendMessage(message: Component, boundChatType: ChatType.Bound) {
        throw UnsupportedOperationException("This action is not supported")
    }

    override fun sendMessage(signedMessage: SignedMessage, boundChatType: ChatType.Bound) {
        throw UnsupportedOperationException("This action is not supported")
    }

    override fun deleteMessage(signature: SignedMessage.Signature) {
        cloudLink.sendPacketToServers(ServerBoundAdventureDeleteMessagePacket(identity().uuid(), signature))
    }

    override fun sendActionBar(message: Component) {
        cloudLink.sendPacketToServers(ServerBoundAdventureSendActionBarPacket(identity().uuid(), message))
    }

    override fun sendPlayerListHeader(header: Component) {
        cloudLink.sendPacketToServers(ServerBoundAdventureSendPlayerListHeaderPacket(identity().uuid(), header))
    }

    override fun sendPlayerListFooter(footer: Component) {
        cloudLink.sendPacketToServers(ServerBoundAdventureSendPlayerListFooterPacket(identity().uuid(), footer))
    }

    override fun sendPlayerListHeaderAndFooter(header: Component, footer: Component) {
        cloudLink.sendPacketToServers(ServerBoundAdventureSendPlayerListHeaderAndFooterPacket(identity().uuid(), header, footer))
    }

    override fun <T : Any> sendTitlePart(part: TitlePart<T>, value: T) {
        when (part) {
            TitlePart.TITLE -> cloudLink.sendPacketToServers(ServerBoundAdventureSendTitleTitlePacket(identity().uuid(), value as Component))
            TitlePart.SUBTITLE -> cloudLink.sendPacketToServers(ServerBoundAdventureSendTitleSubtitlePacket(identity().uuid(), value as Component))
            TitlePart.TIMES -> cloudLink.sendPacketToServers(ServerBoundAdventureSendTitleTimesPacket(identity().uuid(), value as Title.Times))
            else -> throw UnsupportedOperationException("This title part '${part}' is not supported")
        }
    }

    override fun showTitle(title: Title) {
        cloudLink.sendPacketToServers(ServerBoundAdventureSendTitlePacket(identity().uuid(), title))
    }

    override fun clearTitle() {
        cloudLink.sendPacketToServers(ServerBoundAdventureClearTitlePacket(identity().uuid()))
    }

    override fun resetTitle() {
        cloudLink.sendPacketToServers(ServerBoundAdventureResetTitlePacket(identity().uuid()))
    }

    override fun showBossBar(bar: BossBar) {
        throw UnsupportedOperationException("This action is not supported")
    }

    override fun hideBossBar(bar: BossBar) {
        throw UnsupportedOperationException("This action is not supported")
    }

    override fun playSound(sound: Sound) {
        cloudLink.sendPacketToServers(ServerBoundAdventurePlaySoundPacket(identity().uuid(), sound))
    }

    override fun playSound(sound: Sound, x: Double, y: Double, z: Double) {
        cloudLink.sendPacketToServers(ServerBoundAdventurePlaySoundAtPacket(identity().uuid(), sound, x, y, z))
    }

    override fun playSound(sound: Sound, emitter: Sound.Emitter) {
        throw UnsupportedOperationException("This action is not supported")
    }

    override fun stopSound(stop: SoundStop) {
        cloudLink.sendPacketToServers(ServerBoundAdventureStopSoundPacket(identity().uuid(), stop))
    }

    override fun openBook(book: Book) {
        cloudLink.sendPacketToServers(ServerBoundAdventureOpenBookPacket(identity().uuid(), book))
    }

    override fun sendResourcePacks(request: ResourcePackRequest) {
        throw UnsupportedOperationException("This action is not supported")
    }

    override fun removeResourcePacks(id: UUID, vararg others: UUID) {
        throw UnsupportedOperationException("This action is not supported")
    }

    override fun clearResourcePacks() {
        throw UnsupportedOperationException("This action is not supported")
    }
}
