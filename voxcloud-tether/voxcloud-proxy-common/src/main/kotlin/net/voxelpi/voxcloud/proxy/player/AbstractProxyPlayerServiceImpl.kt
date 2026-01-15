package net.voxelpi.voxcloud.proxy.player

import net.voxelpi.voxcloud.cloud.api.util.containsAll
import net.voxelpi.voxcloud.cloud.link.protocol.proxybound.ProxyBoundSendPlayersToLobbyPacket
import net.voxelpi.voxcloud.cloud.link.protocol.proxybound.ProxyBoundSendPlayersToServerPacket
import net.voxelpi.voxcloud.cloud.link.protocol.proxybound.ProxyBoundSendPlayersToServerTagPacket
import net.voxelpi.voxcloud.cloud.player.AbstractCloudPlayerServiceImpl
import net.voxelpi.voxcloud.proxy.api.ProxyCloudBridge
import net.voxelpi.voxcloud.proxy.api.link.ProxyCloudLink
import net.voxelpi.voxcloud.proxy.api.link.registerHandler
import net.voxelpi.voxcloud.proxy.api.player.ProxyPlayerService

abstract class AbstractProxyPlayerServiceImpl<out P : AbstractProxyPlayerImpl>(
    protected val cloudLink: ProxyCloudLink,
) : ProxyPlayerService<P>, AbstractCloudPlayerServiceImpl {

    init {
        cloudLink.registerHandler { packet: ProxyBoundSendPlayersToServerPacket, _ ->
            val server = ProxyCloudBridge.proxy.instanceService.server(packet.serverId) ?: return@registerHandler
            val players = packet.players.mapNotNull(::player)

            for (player in players) {
                player.sendToServer(server, silent = packet.silent)
            }
        }
        cloudLink.registerHandler { packet: ProxyBoundSendPlayersToServerTagPacket, _ ->
            val server = ProxyCloudBridge.proxy.instanceService.selectServer(containsAll(packet.serverTags)) ?: return@registerHandler
            val players = packet.players.mapNotNull(::player)

            for (player in players) {
                player.sendToServer(server, silent = packet.silent)
            }
        }
        cloudLink.registerHandler { packet: ProxyBoundSendPlayersToLobbyPacket, _ ->
            val players = packet.players.mapNotNull(::player)

            for (player in players) {
                player.sendToAnyLobby(silent = packet.silent)
            }
        }
    }
}
