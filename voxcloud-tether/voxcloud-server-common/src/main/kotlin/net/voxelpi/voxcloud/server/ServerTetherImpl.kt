package net.voxelpi.voxcloud.server

import net.voxelpi.voxcloud.server.adventure.CloudPlayerAudienceHandler
import net.voxelpi.voxcloud.server.api.ServerTether
import net.voxelpi.voxcloud.server.instance.ServerInstanceServiceImpl
import net.voxelpi.voxcloud.server.link.RabbitMQServerCloudLink
import net.voxelpi.voxcloud.server.message.ServerTetherMessageService
import net.voxelpi.voxcloud.server.player.ServerCloudPlayerServiceImpl
import net.voxelpi.voxcloud.tether.TetherImpl

abstract class ServerTetherImpl : TetherImpl(), ServerTether {

    abstract override val cloudLink: RabbitMQServerCloudLink

    abstract override val config: ServerTetherConfig

    abstract override val messageService: ServerTetherMessageService

    abstract override val cloudPlayerService: ServerCloudPlayerServiceImpl

    abstract override val cloudInstanceService: ServerInstanceServiceImpl

    abstract val cloudPlayerAudienceHandler: CloudPlayerAudienceHandler
}
