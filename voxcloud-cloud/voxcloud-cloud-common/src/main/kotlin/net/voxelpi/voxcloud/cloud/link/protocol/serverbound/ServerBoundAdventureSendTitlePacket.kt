package net.voxelpi.voxcloud.cloud.link.protocol.serverbound

import net.kyori.adventure.text.Component
import net.kyori.adventure.title.Title
import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier
import net.voxelpi.voxcloud.cloud.api.link.protocol.serverbound.ServerBoundPacket
import java.time.Duration
import java.util.UUID

@PacketIdentifier("audience", "send_title")
@JvmRecord
data class ServerBoundAdventureSendTitlePacket(
    val player: UUID,
    val title: Component,
    val subtitle: Component,
    val fadeIn: Long?,
    val stay: Long?,
    val fadeOut: Long?,
) : ServerBoundPacket {

    constructor(player: UUID, title: Title) : this(
        player,
        title.title(),
        title.subtitle(),
        title.times()?.fadeIn()?.toMillis(),
        title.times()?.stay()?.toMillis(),
        title.times()?.fadeOut()?.toMillis(),
    )

    fun title(): Title {
        val fadeIn = fadeIn?.let(Duration::ofMillis)
        val stay = stay?.let(Duration::ofMillis)
        val fadeOut = fadeOut?.let(Duration::ofMillis)
        val times = if (fadeIn != null && stay != null && fadeOut != null) {
            Title.Times.times(stay, fadeIn, stay)
        } else {
            null
        }

        return Title.title(title, subtitle, times)
    }
}
