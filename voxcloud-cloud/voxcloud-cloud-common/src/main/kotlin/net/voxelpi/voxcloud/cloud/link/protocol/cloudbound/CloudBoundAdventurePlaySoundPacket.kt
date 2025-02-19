package net.voxelpi.voxcloud.cloud.link.protocol.cloudbound

import net.kyori.adventure.sound.Sound
import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier
import net.voxelpi.voxcloud.cloud.api.link.protocol.cloudbound.CloudBoundPacket
import java.util.UUID

@PacketIdentifier("audience", "play_sound")
@JvmRecord
data class CloudBoundAdventurePlaySoundPacket(
    val player: UUID,
    val sound: Sound,
) : CloudBoundPacket
