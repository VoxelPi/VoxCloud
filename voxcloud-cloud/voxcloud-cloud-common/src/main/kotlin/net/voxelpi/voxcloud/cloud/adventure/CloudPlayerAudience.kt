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
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.CloudBoundAdventureClearTitlePacket
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.CloudBoundAdventureDeleteMessagePacket
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.CloudBoundAdventureOpenBookPacket
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.CloudBoundAdventurePlaySoundAtPacket
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.CloudBoundAdventurePlaySoundPacket
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.CloudBoundAdventureResetTitlePacket
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.CloudBoundAdventureSendActionBarPacket
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.CloudBoundAdventureSendMessagePacket
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.CloudBoundAdventureSendPlayerListFooterPacket
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.CloudBoundAdventureSendPlayerListHeaderAndFooterPacket
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.CloudBoundAdventureSendPlayerListHeaderPacket
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.CloudBoundAdventureSendTitlePacket
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.CloudBoundAdventureSendTitleSubtitlePacket
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.CloudBoundAdventureSendTitleTimesPacket
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.CloudBoundAdventureSendTitleTitlePacket
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.CloudBoundAdventureStopSoundPacket
import java.util.UUID

/**
 * An audience implementation that forwards the actions to the server of the cloud the player is currently online.
 */
interface CloudPlayerAudience : Audience, Identified {

    val cloudLink: CloudLink

    override fun sendMessage(message: Component) {
        cloudLink.sendPacketToCloud(CloudBoundAdventureSendMessagePacket(identity().uuid(), message))
    }

    override fun sendMessage(message: Component, boundChatType: ChatType.Bound) {
        throw UnsupportedOperationException("This action is not supported")
    }

    override fun sendMessage(signedMessage: SignedMessage, boundChatType: ChatType.Bound) {
        throw UnsupportedOperationException("This action is not supported")
    }

    override fun deleteMessage(signature: SignedMessage.Signature) {
        cloudLink.sendPacketToCloud(CloudBoundAdventureDeleteMessagePacket(identity().uuid(), signature))
    }

    override fun sendActionBar(message: Component) {
        cloudLink.sendPacketToCloud(CloudBoundAdventureSendActionBarPacket(identity().uuid(), message))
    }

    override fun sendPlayerListHeader(header: Component) {
        cloudLink.sendPacketToCloud(CloudBoundAdventureSendPlayerListHeaderPacket(identity().uuid(), header))
    }

    override fun sendPlayerListFooter(footer: Component) {
        cloudLink.sendPacketToCloud(CloudBoundAdventureSendPlayerListFooterPacket(identity().uuid(), footer))
    }

    override fun sendPlayerListHeaderAndFooter(header: Component, footer: Component) {
        cloudLink.sendPacketToCloud(CloudBoundAdventureSendPlayerListHeaderAndFooterPacket(identity().uuid(), header, footer))
    }

    override fun <T> sendTitlePart(part: TitlePart<T?>, value: T) {
        when (part) {
            TitlePart.TITLE -> cloudLink.sendPacketToCloud(CloudBoundAdventureSendTitleTitlePacket(identity().uuid(), value as Component))
            TitlePart.SUBTITLE -> cloudLink.sendPacketToCloud(CloudBoundAdventureSendTitleSubtitlePacket(identity().uuid(), value as Component))
            TitlePart.TIMES -> cloudLink.sendPacketToCloud(CloudBoundAdventureSendTitleTimesPacket(identity().uuid(), value as Title.Times))
            else -> throw UnsupportedOperationException("This title part '${part}' is not supported")
        }
    }

    override fun showTitle(title: Title) {
        cloudLink.sendPacketToCloud(CloudBoundAdventureSendTitlePacket(identity().uuid(), title))
    }

    override fun clearTitle() {
        cloudLink.sendPacketToCloud(CloudBoundAdventureClearTitlePacket(identity().uuid()))
    }

    override fun resetTitle() {
        cloudLink.sendPacketToCloud(CloudBoundAdventureResetTitlePacket(identity().uuid()))
    }

    override fun showBossBar(bar: BossBar) {
        throw UnsupportedOperationException("This action is not supported")
    }

    override fun hideBossBar(bar: BossBar) {
        throw UnsupportedOperationException("This action is not supported")
    }

    override fun playSound(sound: Sound) {
        cloudLink.sendPacketToCloud(CloudBoundAdventurePlaySoundPacket(identity().uuid(), sound))
    }

    override fun playSound(sound: Sound, x: Double, y: Double, z: Double) {
        cloudLink.sendPacketToCloud(CloudBoundAdventurePlaySoundAtPacket(identity().uuid(), sound, x, y, z))
    }

    override fun playSound(sound: Sound, emitter: Sound.Emitter) {
        throw UnsupportedOperationException("This action is not supported")
    }

    override fun stopSound(stop: SoundStop) {
        cloudLink.sendPacketToCloud(CloudBoundAdventureStopSoundPacket(identity().uuid(), stop))
    }

    override fun openBook(book: Book) {
        cloudLink.sendPacketToCloud(CloudBoundAdventureOpenBookPacket(identity().uuid(), book))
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
