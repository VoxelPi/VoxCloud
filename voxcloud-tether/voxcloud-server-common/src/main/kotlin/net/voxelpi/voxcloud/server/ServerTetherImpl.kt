package net.voxelpi.voxcloud.server

import net.voxelpi.voxcloud.server.adventure.CloudPlayerAudienceHandler
import net.voxelpi.voxcloud.server.api.ServerTether
import net.voxelpi.voxcloud.server.message.ServerTetherMessageService
import net.voxelpi.voxcloud.server.player.ServerPlayerServiceImpl
import net.voxelpi.voxcloud.tether.TetherImpl

abstract class ServerTetherImpl : TetherImpl(), ServerTether {

    abstract override val config: ServerTetherConfig

    abstract override val messageService: ServerTetherMessageService

    abstract override val serverPlayerService: ServerPlayerServiceImpl

    abstract val cloudPlayerAudienceHandler: CloudPlayerAudienceHandler
}
