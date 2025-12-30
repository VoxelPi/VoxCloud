package net.voxelpi.voxcloud.tether.message

import net.kyori.adventure.audience.Audience
import net.kyori.moonshine.annotation.Message
import net.voxelpi.mclib.api.message.Receiver
import net.voxelpi.voxcloud.cloud.message.CloudMessageService

interface TetherMessageService : CloudMessageService {

    @Message("error.only_players")
    fun sendErrorOnlyPlayers(
        @Receiver receiver: Audience,
    )
}
