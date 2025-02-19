package net.voxelpi.voxcloud.cloud.link.protocol.cloudbound

import net.kyori.adventure.inventory.Book
import net.kyori.adventure.text.Component
import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier
import net.voxelpi.voxcloud.cloud.api.link.protocol.cloudbound.CloudBoundPacket
import java.util.UUID

@PacketIdentifier("audience", "send_message")
@JvmRecord
data class CloudBoundAdventureOpenBookPacket(
    val player: UUID,
    val title: Component,
    val author: Component,
    val pages: List<Component>,
) : CloudBoundPacket {

    constructor(player: UUID, book: Book) : this(player, book.title(), book.author(), book.pages())

    fun book(): Book {
        return Book.book(title, author, pages)
    }
}
