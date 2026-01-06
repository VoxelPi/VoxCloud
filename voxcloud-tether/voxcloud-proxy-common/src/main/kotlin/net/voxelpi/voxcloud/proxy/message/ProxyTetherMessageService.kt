package net.voxelpi.voxcloud.proxy.message

import net.kyori.adventure.audience.Audience
import net.kyori.adventure.text.Component
import net.kyori.moonshine.annotation.Message
import net.kyori.moonshine.annotation.Placeholder
import net.voxelpi.mclib.api.message.Receiver
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.tether.message.TetherMessageService

interface ProxyTetherMessageService : TetherMessageService {

    @Message("resource_pack.prompt")
    fun resourcePackPrompt(): Component

    @Message("player_send_to_server")
    fun sendPlayerSendToServer(
        @Receiver receiver: Audience,
        @Placeholder("server") server: String,
    )

    @Message("player_send_to_server")
    fun playerSendToServer(
        @Placeholder("server") server: String,
    ): Component

    @Message("command.whereami.self")
    fun sendWhereAmISelf(
        @Receiver receiver: Audience,
        @Placeholder("proxy") proxyId: CloudId,
        @Placeholder("server") serverId: CloudId?,
    )

    @Message("command.whereami.other")
    fun sendWhereAmIOther(
        @Receiver receiver: Audience,
        @Placeholder("player_display_name") playerDisplayName: Component,
        @Placeholder("proxy") proxyId: CloudId,
        @Placeholder("server") serverId: CloudId?,
    )

    @Message("command.hub")
    fun sendHubSuccess(
        @Receiver receiver: Audience,
    )

    @Message("command.player.info")
    fun sendPlayerInfo(
        @Receiver receiver: Audience,
        @Placeholder("player_username") username: String,
        @Placeholder("player_uuid") uniqueId: String,
        @Placeholder("player_rank") rank: Component,
        @Placeholder("player_proxy") proxy: String,
        @Placeholder("player_proxy_uuid") proxyUniqueId: String,
        @Placeholder("player_server") server: String,
        @Placeholder("player_server_uuid") serverUniqueId: String,
        @Placeholder("first_online") firstOnline: String,
        @Placeholder("play_time") playTime: String,
    )

    @Message("command.user.info")
    fun sendUserInfo(
        @Receiver receiver: Audience,
        @Placeholder("user_username") username: String,
        @Placeholder("user_uuid") uniqueId: String,
        @Placeholder("user_is_online") isOnline: Component,
        @Placeholder("user_rank") rank: Component,
        @Placeholder("first_online") firstOnline: String,
        @Placeholder("last_online") lastOnline: String,
        @Placeholder("play_time") playTime: String,
    )

    @Message("command.ping.self")
    fun sendPingSelf(
        @Receiver receiver: Audience,
        @Placeholder("ping") ping: Component,
    )

    @Message("command.ping.other")
    fun sendPingOther(
        @Receiver receiver: Audience,
        @Placeholder("player_display_name") playerDisplayName: Component,
        @Placeholder("ping") ping: Component,
    )

    @Message("command.queue.not_in_queue")
    fun sendQueueNotInQueue(
        @Receiver receiver: Audience,
    )

    @Message("command.queue.join_queue")
    fun sendQueueJoinQueue(
        @Receiver receiver: Audience,
        @Placeholder("queue") queue: Component,
    )

    @Message("command.queue.leave_queue")
    fun sendQueueLeaveQueue(
        @Receiver receiver: Audience,
        @Placeholder("queue") queue: Component,
    )

    // region common error messages

    @Message("error.error_occurred")
    fun sendErrorGeneric(
        @Receiver receiver: Audience,
    )

    @Message("error.player_not_found")
    fun sendErrorPlayerNotFound(
        @Receiver receiver: Audience,
        @Placeholder("player") username: String,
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

    @Message("error.queue_not_found")
    fun sendErrorNoQueueFound(
        @Receiver receiver: Audience,
        @Placeholder("queue") queue: String,
    )

    // endregion
}
