package net.voxelpi.voxcloud.cloud.link.protocol.serverbound

import net.kyori.adventure.title.Title
import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier
import net.voxelpi.voxcloud.cloud.api.link.protocol.serverbound.ServerBoundPacket
import java.time.Duration
import java.util.UUID

@PacketIdentifier("audience", "send_title_times")
@JvmRecord
data class ServerBoundAdventureSendTitleTimesPacket(
    val player: UUID,
    val fadeIn: Long,
    val stay: Long,
    val fadeOut: Long,
) : ServerBoundPacket {

    constructor(player: UUID, times: Title.Times) : this(
        player,
        times.fadeIn().toMillis(),
        times.stay().toMillis(),
        times.fadeOut().toMillis()
    )

    fun times(): Title.Times {
        return Title.Times.times(Duration.ofMillis(fadeIn), Duration.ofMillis(stay), Duration.ofMillis(fadeOut))
    }
}
