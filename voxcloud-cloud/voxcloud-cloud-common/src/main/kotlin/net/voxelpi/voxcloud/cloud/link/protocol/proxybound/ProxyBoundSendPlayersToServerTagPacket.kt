package net.voxelpi.voxcloud.cloud.link.protocol.proxybound

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier
import net.voxelpi.voxcloud.cloud.api.link.protocol.proxybound.ProxyBoundPacket
import java.util.UUID

@PacketIdentifier("voxcloud", "send_players_to_server_tag")
@JvmRecord
data class ProxyBoundSendPlayersToServerTagPacket(
    val players: Set<UUID>,
    val serverTags: Set<Key>,
    val silent: Boolean,
) : ProxyBoundPacket
