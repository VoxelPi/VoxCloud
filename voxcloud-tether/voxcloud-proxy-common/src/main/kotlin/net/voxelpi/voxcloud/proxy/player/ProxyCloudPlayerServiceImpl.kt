package net.voxelpi.voxcloud.proxy.player

import net.voxelpi.voxcloud.cloud.link.protocol.proxybound.ProxyBoundSendPlayersToLobbyPacket
import net.voxelpi.voxcloud.cloud.link.protocol.proxybound.ProxyBoundSendPlayersToServerPacket
import net.voxelpi.voxcloud.cloud.link.protocol.proxybound.ProxyBoundSendPlayersToServerTagPacket
import net.voxelpi.voxcloud.cloud.player.CloudPlayerServiceImpl
import net.voxelpi.voxcloud.proxy.ProxyTetherImpl
import net.voxelpi.voxcloud.proxy.api.ProxyTether
import net.voxelpi.voxcloud.proxy.api.link.ProxyCloudLink
import net.voxelpi.voxcloud.proxy.api.link.registerHandler
import net.voxelpi.voxcloud.proxy.api.player.ProxyCloudPlayerService
import java.util.UUID

abstract class ProxyCloudPlayerServiceImpl(
    protected val cloudLink: ProxyCloudLink,
) : ProxyCloudPlayerService, CloudPlayerServiceImpl {

    init {
        cloudLink.registerHandler { packet: ProxyBoundSendPlayersToServerPacket, _ ->
            val server = (ProxyTether.get() as ProxyTetherImpl).instanceService.server(packet.serverId) ?: return@registerHandler
            val players = packet.players.mapNotNull(::player)

            for (player in players) {
                player.sendToServer(server, silent = packet.silent)
            }
        }
        cloudLink.registerHandler { packet: ProxyBoundSendPlayersToServerTagPacket, _ ->
            val server = (ProxyTether.get() as ProxyTetherImpl).instanceService.findAnyServer(packet.serverTags) ?: return@registerHandler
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

    abstract override fun player(uniqueId: UUID): ProxyCloudPlayerImpl?

    abstract override fun player(username: String): ProxyCloudPlayerImpl?

    abstract override fun players(): Collection<ProxyCloudPlayerImpl>
}
