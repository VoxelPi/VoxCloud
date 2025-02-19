package net.voxelpi.voxcloud.cloud.link.protocol.cloudbound

import net.kyori.adventure.chat.SignedMessage
import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier
import net.voxelpi.voxcloud.cloud.api.link.protocol.cloudbound.CloudBoundPacket
import java.util.Base64
import java.util.UUID

@PacketIdentifier("audience", "delete_message")
@JvmRecord
data class CloudBoundAdventureDeleteMessagePacket(
    val player: UUID,
    val base64signature: String,
) : CloudBoundPacket {

    constructor(player: UUID, signature: SignedMessage.Signature) : this(
        player,
        Base64.getEncoder().encode(signature.bytes()).toString(Charsets.UTF_8),
    )

    fun signature(): SignedMessage.Signature {
        return SignedMessage.signature(Base64.getDecoder().decode(base64signature.toByteArray(Charsets.UTF_8)))
    }
}
