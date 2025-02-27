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

    @Message("command.whereami")
    fun sendWhereAmI(
        @Receiver receiver: Audience,
        @Placeholder("proxy") proxyId: CloudId,
        @Placeholder("server") serverId: CloudId?,
    )

    @Message("command.hub")
    fun sendHubSuccess(
        @Receiver receiver: Audience,
    )

    @Message("command.user.info")
    fun sendUserInfo(
        @Receiver receiver: Audience,
        @Placeholder("user_username") username: String,
        @Placeholder("user_uuid") uniqueId: String,
        @Placeholder("user_is_online") isOnline: Component,
        @Placeholder("first_online") firstOnline: String,
        @Placeholder("last_online") lastOnline: String,
        @Placeholder("play_time") playTime: String,
    )

    @Message("error.user_not_found")
    fun sendErrorUserNotFound(
        @Receiver receiver: Audience,
        @Placeholder("user") username: String,
    )

    @Message("error.already_on_lobby")
    fun sendErrorAlreadyOnLobby(
        @Receiver receiver: Audience,
    )

    @Message("error.no_lobby_found")
    fun sendErrorNoLobbyFound(
        @Receiver receiver: Audience,
    )
}
