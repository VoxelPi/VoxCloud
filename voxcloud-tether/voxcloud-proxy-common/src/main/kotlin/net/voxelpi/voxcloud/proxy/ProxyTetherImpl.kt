package net.voxelpi.voxcloud.proxy

import net.voxelpi.voxcloud.proxy.api.ProxyTether
import net.voxelpi.voxcloud.proxy.command.ProxyCloudCommandService
import net.voxelpi.voxcloud.proxy.instance.ProxyInstanceServiceImpl
import net.voxelpi.voxcloud.proxy.link.RabbitMQProxyCloudLink
import net.voxelpi.voxcloud.proxy.message.ProxyTetherMessageService
import net.voxelpi.voxcloud.tether.TetherImpl

abstract class ProxyTetherImpl : ProxyTether, TetherImpl() {

    abstract override val cloudLink: RabbitMQProxyCloudLink

    abstract override val config: ProxyTetherConfig

    abstract override val messageService: ProxyTetherMessageService

    abstract override val instance: TetherProxyImpl

    abstract override val instanceService: ProxyInstanceServiceImpl

    abstract val commandService: ProxyCloudCommandService<*>
}
