package net.voxelpi.voxcloud.proxy.message

import net.kyori.adventure.text.Component
import net.kyori.moonshine.annotation.Message
import net.kyori.moonshine.annotation.Placeholder
import net.voxelpi.voxcloud.tether.message.TetherMessageService

interface ProxyTetherMessageService : TetherMessageService {

    @Message("motd")
    fun motd(
        @Placeholder("commit") commit: String,
    ): Component
}
