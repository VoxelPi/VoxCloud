package net.voxelpi.voxcloud.controller.command

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.minimessage.MiniMessage

interface CloudCommandSender {

    fun sendMessage(message: String) {
        sendMessage(MiniMessage.miniMessage().deserialize(message))
    }

    fun sendMessage(message: Component)
}
