package net.voxelpi.voxcloud.server.adventure

import net.kyori.adventure.title.TitlePart
import net.voxelpi.voxcloud.cloud.link.RabbitMQCloudLink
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
import net.voxelpi.voxcloud.tether.api.player.TetherPlayerService

/**
 * Listens to adventure packets and performs the actions on the player if the player is on the server.
 */
class CloudPlayerAudienceHandler(
    cloudLink: RabbitMQCloudLink,
    private val playerService: TetherPlayerService,
) {

    init {
        cloudLink.registerCloudHandler { packet: CloudBoundAdventureSendMessagePacket, _ ->
            val player = playerService.player(packet.player) ?: return@registerCloudHandler
            player.sendMessage(packet.message)
        }
        cloudLink.registerCloudHandler { packet: CloudBoundAdventureDeleteMessagePacket, _ ->
            val player = playerService.player(packet.player) ?: return@registerCloudHandler
            player.deleteMessage(packet.signature())
        }
        cloudLink.registerCloudHandler { packet: CloudBoundAdventureSendActionBarPacket, _ ->
            val player = playerService.player(packet.player) ?: return@registerCloudHandler
            player.sendActionBar(packet.message)
        }
        cloudLink.registerCloudHandler { packet: CloudBoundAdventureSendPlayerListHeaderPacket, _ ->
            val player = playerService.player(packet.player) ?: return@registerCloudHandler
            player.sendPlayerListHeader(packet.header)
        }
        cloudLink.registerCloudHandler { packet: CloudBoundAdventureSendPlayerListFooterPacket, _ ->
            val player = playerService.player(packet.player) ?: return@registerCloudHandler
            player.sendPlayerListFooter(packet.footer)
        }
        cloudLink.registerCloudHandler { packet: CloudBoundAdventureSendPlayerListHeaderAndFooterPacket, _ ->
            val player = playerService.player(packet.player) ?: return@registerCloudHandler
            player.sendPlayerListHeaderAndFooter(packet.header, packet.footer)
        }
        cloudLink.registerCloudHandler { packet: CloudBoundAdventureSendTitleTitlePacket, _ ->
            val player = playerService.player(packet.player) ?: return@registerCloudHandler
            player.sendTitlePart(TitlePart.TITLE, packet.title)
        }
        cloudLink.registerCloudHandler { packet: CloudBoundAdventureSendTitleSubtitlePacket, _ ->
            val player = playerService.player(packet.player) ?: return@registerCloudHandler
            player.sendTitlePart(TitlePart.SUBTITLE, packet.subtitle)
        }
        cloudLink.registerCloudHandler { packet: CloudBoundAdventureSendTitleTimesPacket, _ ->
            val player = playerService.player(packet.player) ?: return@registerCloudHandler
            player.sendTitlePart(TitlePart.TIMES, packet.times())
        }
        cloudLink.registerCloudHandler { packet: CloudBoundAdventureSendTitlePacket, _ ->
            val player = playerService.player(packet.player) ?: return@registerCloudHandler
            player.showTitle(packet.title())
        }
        cloudLink.registerCloudHandler { packet: CloudBoundAdventureClearTitlePacket, _ ->
            val player = playerService.player(packet.player) ?: return@registerCloudHandler
            player.clearTitle()
        }
        cloudLink.registerCloudHandler { packet: CloudBoundAdventureResetTitlePacket, _ ->
            val player = playerService.player(packet.player) ?: return@registerCloudHandler
            player.resetTitle()
        }
        cloudLink.registerCloudHandler { packet: CloudBoundAdventurePlaySoundPacket, _ ->
            val player = playerService.player(packet.player) ?: return@registerCloudHandler
            player.playSound(packet.sound)
        }
        cloudLink.registerCloudHandler { packet: CloudBoundAdventurePlaySoundAtPacket, _ ->
            val player = playerService.player(packet.player) ?: return@registerCloudHandler
            player.playSound(packet.sound, packet.x, packet.y, packet.z)
        }
        cloudLink.registerCloudHandler { packet: CloudBoundAdventureStopSoundPacket, _ ->
            val player = playerService.player(packet.player) ?: return@registerCloudHandler
            player.stopSound(packet.soundStop())
        }
        cloudLink.registerCloudHandler { packet: CloudBoundAdventureOpenBookPacket, _ ->
            val player = playerService.player(packet.player) ?: return@registerCloudHandler
            player.openBook(packet.book())
        }
    }
}
