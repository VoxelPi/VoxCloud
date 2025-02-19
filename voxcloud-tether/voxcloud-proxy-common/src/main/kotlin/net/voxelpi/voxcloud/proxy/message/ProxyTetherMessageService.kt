package net.voxelpi.voxcloud.proxy.message

import net.kyori.adventure.audience.Audience
import net.kyori.adventure.text.Component
import net.kyori.moonshine.annotation.Message
import net.kyori.moonshine.annotation.Placeholder
import net.voxelpi.mclib.api.message.Receiver
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.tether.message.TetherMessageService

interface ProxyTetherMessageService : TetherMessageService {

    @Message("motd")
    fun motd(
        @Placeholder("commit") commit: String,
    ): Component

    @Message("whereami")
    fun sendWhereAmI(
        @Receiver receiver: Audience,
        @Placeholder("proxy") proxyId: CloudId,
        @Placeholder("server") serverId: CloudId?,
    )
}
