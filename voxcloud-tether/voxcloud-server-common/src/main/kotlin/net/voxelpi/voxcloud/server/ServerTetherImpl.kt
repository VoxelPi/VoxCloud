package net.voxelpi.voxcloud.server

import net.voxelpi.voxcloud.server.api.ServerTether
import net.voxelpi.voxcloud.server.link.RabbitMQServerCloudLink
import net.voxelpi.voxcloud.server.message.ServerTetherMessageService
import net.voxelpi.voxcloud.tether.TetherImpl

abstract class ServerTetherImpl : TetherImpl(), ServerTether {

    abstract override val link: RabbitMQServerCloudLink

    abstract override val server: AbstractServerContextImpl

    abstract override val config: ServerTetherConfig

    abstract override val messageService: ServerTetherMessageService

    abstract val port: Int
}
