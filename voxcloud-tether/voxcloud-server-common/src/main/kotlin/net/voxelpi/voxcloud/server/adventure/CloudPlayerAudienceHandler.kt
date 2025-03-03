package net.voxelpi.voxcloud.server.adventure

import net.kyori.adventure.title.TitlePart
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
import net.voxelpi.voxcloud.server.api.link.ServerCloudLink
import net.voxelpi.voxcloud.server.api.link.registerHandler
import net.voxelpi.voxcloud.server.player.ServerCloudPlayerServiceImpl

/**
 * Listens to adventure packets and performs the actions on the player if the player is on the server.
 */
class CloudPlayerAudienceHandler(
    cloudLink: ServerCloudLink,
    private val playerService: ServerCloudPlayerServiceImpl,
) {

    init {
        cloudLink.registerHandler { packet: ServerBoundAdventureSendMessagePacket, _ ->
            val player = playerService.serverPlayer(packet.player) ?: return@registerHandler
            player.sendMessage(packet.message)
        }
        cloudLink.registerHandler { packet: ServerBoundAdventureDeleteMessagePacket, _ ->
            val player = playerService.serverPlayer(packet.player) ?: return@registerHandler
            player.deleteMessage(packet.signature())
        }
        cloudLink.registerHandler { packet: ServerBoundAdventureSendActionBarPacket, _ ->
            val player = playerService.serverPlayer(packet.player) ?: return@registerHandler
            player.sendActionBar(packet.message)
        }
        cloudLink.registerHandler { packet: ServerBoundAdventureSendPlayerListHeaderPacket, _ ->
            val player = playerService.serverPlayer(packet.player) ?: return@registerHandler
            player.sendPlayerListHeader(packet.header)
        }
        cloudLink.registerHandler { packet: ServerBoundAdventureSendPlayerListFooterPacket, _ ->
            val player = playerService.serverPlayer(packet.player) ?: return@registerHandler
            player.sendPlayerListFooter(packet.footer)
        }
        cloudLink.registerHandler { packet: ServerBoundAdventureSendPlayerListHeaderAndFooterPacket, _ ->
            val player = playerService.serverPlayer(packet.player) ?: return@registerHandler
            player.sendPlayerListHeaderAndFooter(packet.header, packet.footer)
        }
        cloudLink.registerHandler { packet: ServerBoundAdventureSendTitleTitlePacket, _ ->
            val player = playerService.serverPlayer(packet.player) ?: return@registerHandler
            player.sendTitlePart(TitlePart.TITLE, packet.title)
        }
        cloudLink.registerHandler { packet: ServerBoundAdventureSendTitleSubtitlePacket, _ ->
            val player = playerService.serverPlayer(packet.player) ?: return@registerHandler
            player.sendTitlePart(TitlePart.SUBTITLE, packet.subtitle)
        }
        cloudLink.registerHandler { packet: ServerBoundAdventureSendTitleTimesPacket, _ ->
            val player = playerService.serverPlayer(packet.player) ?: return@registerHandler
            player.sendTitlePart(TitlePart.TIMES, packet.times())
        }
        cloudLink.registerHandler { packet: ServerBoundAdventureSendTitlePacket, _ ->
            val player = playerService.serverPlayer(packet.player) ?: return@registerHandler
            player.showTitle(packet.title())
        }
        cloudLink.registerHandler { packet: ServerBoundAdventureClearTitlePacket, _ ->
            val player = playerService.serverPlayer(packet.player) ?: return@registerHandler
            player.clearTitle()
        }
        cloudLink.registerHandler { packet: ServerBoundAdventureResetTitlePacket, _ ->
            val player = playerService.serverPlayer(packet.player) ?: return@registerHandler
            player.resetTitle()
        }
        cloudLink.registerHandler { packet: ServerBoundAdventurePlaySoundPacket, _ ->
            val player = playerService.serverPlayer(packet.player) ?: return@registerHandler
            player.playSound(packet.sound)
        }
        cloudLink.registerHandler { packet: ServerBoundAdventurePlaySoundAtPacket, _ ->
            val player = playerService.serverPlayer(packet.player) ?: return@registerHandler
            player.playSound(packet.sound, packet.x, packet.y, packet.z)
        }
        cloudLink.registerHandler { packet: ServerBoundAdventureStopSoundPacket, _ ->
            val player = playerService.serverPlayer(packet.player) ?: return@registerHandler
            player.stopSound(packet.soundStop())
        }
        cloudLink.registerHandler { packet: ServerBoundAdventureOpenBookPacket, _ ->
            val player = playerService.serverPlayer(packet.player) ?: return@registerHandler
            player.openBook(packet.book())
        }
    }
}
