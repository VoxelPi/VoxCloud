package net.voxelpi.voxcloud.cloud.link.protocol.proxybound

import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier
import net.voxelpi.voxcloud.cloud.api.link.protocol.proxybound.ProxyBoundPacket
import java.util.UUID

@PacketIdentifier("voxcloud", "send_players_to_lobby")
@JvmRecord
data class ProxyBoundSendPlayersToLobbyPacket(
    val players: Set<UUID>,
    val silent: Boolean,
) : ProxyBoundPacket
