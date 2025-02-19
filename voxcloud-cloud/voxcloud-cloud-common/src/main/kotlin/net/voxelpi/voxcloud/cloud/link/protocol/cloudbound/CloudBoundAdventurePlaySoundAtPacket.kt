package net.voxelpi.voxcloud.cloud.link.protocol.cloudbound

import net.kyori.adventure.sound.Sound
import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier
import net.voxelpi.voxcloud.cloud.api.link.protocol.cloudbound.CloudBoundPacket
import java.util.UUID

@PacketIdentifier("audience", "play_sound_at")
@JvmRecord
data class CloudBoundAdventurePlaySoundAtPacket(
    val player: UUID,
    val sound: Sound,
    val x: Double,
    val y: Double,
    val z: Double,
) : CloudBoundPacket
