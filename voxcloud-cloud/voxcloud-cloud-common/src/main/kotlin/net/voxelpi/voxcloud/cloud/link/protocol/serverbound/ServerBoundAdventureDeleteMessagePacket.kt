package net.voxelpi.voxcloud.cloud.link.protocol.serverbound

import net.kyori.adventure.chat.SignedMessage
import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier
import net.voxelpi.voxcloud.cloud.api.link.protocol.serverbound.ServerBoundPacket
import java.util.Base64
import java.util.UUID

@PacketIdentifier("audience", "delete_message")
@JvmRecord
data class ServerBoundAdventureDeleteMessagePacket(
    val player: UUID,
    val base64signature: String,
) : ServerBoundPacket {

    constructor(player: UUID, signature: SignedMessage.Signature) : this(
        player,
        Base64.getEncoder().encode(signature.bytes()).toString(Charsets.UTF_8),
    )

    fun signature(): SignedMessage.Signature {
        return SignedMessage.signature(Base64.getDecoder().decode(base64signature.toByteArray(Charsets.UTF_8)))
    }
}
