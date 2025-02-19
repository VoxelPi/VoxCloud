package net.voxelpi.voxcloud.cloud.link.protocol.serverbound

import net.kyori.adventure.inventory.Book
import net.kyori.adventure.text.Component
import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier
import net.voxelpi.voxcloud.cloud.api.link.protocol.serverbound.ServerBoundPacket
import java.util.UUID

@PacketIdentifier("audience", "send_message")
@JvmRecord
data class ServerBoundAdventureOpenBookPacket(
    val player: UUID,
    val title: Component,
    val author: Component,
    val pages: List<Component>,
) : ServerBoundPacket {

    constructor(player: UUID, book: Book) : this(player, book.title(), book.author(), book.pages())

    fun book(): Book {
        return Book.book(title, author, pages)
    }
}
