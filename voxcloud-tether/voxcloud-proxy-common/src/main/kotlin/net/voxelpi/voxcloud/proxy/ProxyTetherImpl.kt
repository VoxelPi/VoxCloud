package net.voxelpi.voxcloud.proxy

import net.voxelpi.voxcloud.proxy.api.ProxyTether
import net.voxelpi.voxcloud.proxy.command.ProxyCloudCommandService
import net.voxelpi.voxcloud.proxy.instance.ProxyInstanceServiceImpl
import net.voxelpi.voxcloud.proxy.link.RabbitMQProxyCloudLink
import net.voxelpi.voxcloud.proxy.message.ProxyTetherMessageService
import net.voxelpi.voxcloud.proxy.player.ProxyPlayerQueueService
import net.voxelpi.voxcloud.tether.TetherImpl
import org.slf4j.Logger

abstract class ProxyTetherImpl : ProxyTether, TetherImpl() {

    abstract val logger: Logger

    abstract override val cloudLink: RabbitMQProxyCloudLink

    abstract override val config: ProxyTetherConfig

    abstract override val messageService: ProxyTetherMessageService

    abstract override val instance: TetherProxyImpl

    abstract override val instanceService: ProxyInstanceServiceImpl

    abstract val joinQueueService: ProxyPlayerQueueService

    abstract val commandService: ProxyCloudCommandService<*>
}
