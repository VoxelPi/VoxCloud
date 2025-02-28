package net.voxelpi.voxcloud.cloud.link.protocol.proxybound

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier
import net.voxelpi.voxcloud.cloud.api.link.protocol.proxybound.ProxyBoundPacket
import java.util.UUID

@PacketIdentifier("voxcloud", "send_players_to_server")
@JvmRecord
data class ProxyBoundSendPlayersToServerPacket(
    val players: Set<UUID>,
    val serverId: CloudId,
    val silent: Boolean,
) : ProxyBoundPacket
