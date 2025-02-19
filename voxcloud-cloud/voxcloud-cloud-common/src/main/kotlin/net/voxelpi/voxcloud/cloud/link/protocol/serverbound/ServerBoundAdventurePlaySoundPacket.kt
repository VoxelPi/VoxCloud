package net.voxelpi.voxcloud.cloud.link.protocol.serverbound

import net.kyori.adventure.sound.Sound
import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier
import net.voxelpi.voxcloud.cloud.api.link.protocol.serverbound.ServerBoundPacket
import java.util.UUID

@PacketIdentifier("audience", "play_sound")
@JvmRecord
data class ServerBoundAdventurePlaySoundPacket(
    val player: UUID,
    val sound: Sound,
) : ServerBoundPacket
