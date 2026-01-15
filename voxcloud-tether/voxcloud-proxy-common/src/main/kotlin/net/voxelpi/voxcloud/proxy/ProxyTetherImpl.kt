package net.voxelpi.voxcloud.proxy

import net.voxelpi.voxcloud.proxy.api.ProxyTether
import net.voxelpi.voxcloud.proxy.command.ProxyCloudCommandService
import net.voxelpi.voxcloud.proxy.link.RabbitMQProxyCloudLink
import net.voxelpi.voxcloud.proxy.message.ProxyTetherMessageService
import net.voxelpi.voxcloud.tether.TetherImpl
import net.voxelpi.voxcloud.tether.TetherOperationMode
import org.slf4j.Logger

abstract class ProxyTetherImpl(
    mode: TetherOperationMode,
) : TetherImpl(mode), ProxyTether {

    abstract val logger: Logger

    abstract override val link: RabbitMQProxyCloudLink

    abstract override val proxy: AbstractProxyContextImpl

    abstract override val config: ProxyTetherConfig

    abstract override val messageService: ProxyTetherMessageService

    abstract val commandService: ProxyCloudCommandService<*>
}
