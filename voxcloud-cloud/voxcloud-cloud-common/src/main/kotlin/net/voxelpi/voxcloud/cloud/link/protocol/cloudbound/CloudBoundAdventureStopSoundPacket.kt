package net.voxelpi.voxcloud.cloud.link.protocol.cloudbound

import net.kyori.adventure.key.Key
import net.kyori.adventure.sound.Sound
import net.kyori.adventure.sound.SoundStop
import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier
import net.voxelpi.voxcloud.cloud.api.link.protocol.cloudbound.CloudBoundPacket
import java.util.UUID

@PacketIdentifier("audience", "stop_sound")
@JvmRecord
data class CloudBoundAdventureStopSoundPacket(
    val player: UUID,
    val source: Sound.Source?,
    val sound: Key?,
) : CloudBoundPacket {

    constructor(player: UUID, soundStop: SoundStop) : this(player, soundStop.source(), soundStop.sound())

    fun soundStop(): SoundStop {
        return if (source == null) {
            if (sound == null) {
                SoundStop.all()
            } else {
                SoundStop.named(sound)
            }
        } else {
            if (sound == null) {
                SoundStop.source(source)
            } else {
                SoundStop.namedOnSource(sound, source)
            }
        }
    }
}
