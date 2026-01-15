package net.voxelpi.voxcloud.proxy.velocity

import com.velocitypowered.api.proxy.ProxyServer
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import net.voxelpi.voxcloud.cloud.CloudContextImpl
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntitySubscription
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.proxy.ProxyProperties
import net.voxelpi.voxcloud.cloud.config.ProxyConfig
import net.voxelpi.voxcloud.cloud.instance.proxy.InternalProxyProperties
import net.voxelpi.voxcloud.proxy.AbstractProxyContextImpl
import net.voxelpi.voxcloud.proxy.link.RabbitMQProxyCloudLink
import net.voxelpi.voxcloud.proxy.player.ProxyPlayerQueueService
import net.voxelpi.voxcloud.proxy.velocity.api.VelocityProxyContext
import net.voxelpi.voxcloud.proxy.velocity.instance.VelocityProxyInstanceImpl
import net.voxelpi.voxcloud.proxy.velocity.instance.VelocityProxyInstanceServiceImpl
import net.voxelpi.voxcloud.proxy.velocity.player.VelocityProxyPlayerServiceImpl
import net.voxelpi.voxcloud.tether.TetherOperationMode
import org.slf4j.Logger

class VelocityProxyContextImpl private constructor(
    override val tether: VelocityProxyTetherImpl,
    plugin: VelocityProxyTetherPlugin,
    cloud: CloudContextImpl,
    link: RabbitMQProxyCloudLink,
    val minecraftProxy: ProxyServer,
    entity: CloudEntitySubscription,
    logger: Logger,
) : AbstractProxyContextImpl(tether, InstancePlatform.Proxy.Velocity, entity), VelocityProxyContext, VelocityProxyInstanceImpl {

    override val playerService: VelocityProxyPlayerServiceImpl = VelocityProxyPlayerServiceImpl(tether, minecraftProxy, plugin, link, cloud.userService.dataStorage)

    override val instanceService: VelocityProxyInstanceServiceImpl = runBlocking { VelocityProxyInstanceServiceImpl.create(cloud.entityService, this@VelocityProxyContextImpl, logger).getOrThrow() }

    override val joinQueueService: ProxyPlayerQueueService = runBlocking { ProxyPlayerQueueService.create(cloud.entityService, playerService, properties[InternalProxyProperties.JOIN_QUEUES] ?: ProxyConfig.JoinQueues(emptyMap())).getOrThrow() }

    private val pingService: PingService = PingService(minecraftProxy, plugin, properties[InternalProxyProperties.PING_RESPONSE] ?: ProxyConfig.PingResponse(emptyList(), 1, true, null))

    init {
        // Load services
        playerService.resourcePackSource = properties[InternalProxyProperties.RESOURCE_PACK]
        playerService.tabList = properties[InternalProxyProperties.TAB_LIST] ?: ProxyConfig.TabList(emptyList(), emptyList())
    }

    suspend fun reload() {
        joinQueueService.loadConfig(properties[InternalProxyProperties.JOIN_QUEUES]!!)
        playerService.tabList = properties[InternalProxyProperties.TAB_LIST]!!
        pingService.config = properties[InternalProxyProperties.PING_RESPONSE]!!
        playerService.resourcePackSource = properties[InternalProxyProperties.RESOURCE_PACK]!!
        tether.coroutineScope.launch {
            properties.modify {
                this[ProxyProperties.MAX_PLAYER_COUNT] = this[InternalProxyProperties.PING_RESPONSE]!!.maxPlayers
            }
        }
    }

    override suspend fun cleanup() {
        instanceService.cleanup()
        super.cleanup()
    }

    companion object {

        /**
         * Creates a new velocity proxy context.
         */
        suspend fun create(
            tether: VelocityProxyTetherImpl,
            plugin: VelocityProxyTetherPlugin,
            cloud: CloudContextImpl,
            link: RabbitMQProxyCloudLink,
            minecraftProxy: ProxyServer,
            mode: TetherOperationMode,
            logger: Logger,
        ): Result<VelocityProxyContextImpl> = runCatching {
            // Acquire the proxy cloud entity.
            val entity = acquireProxyEntity(
                tether.id,
                cloud.entityService,
                mode,
                {
                    this[ProxyProperties.MAX_PLAYER_COUNT] = this[InternalProxyProperties.PING_RESPONSE]?.maxPlayers ?: 0
                },
            ).getOrThrow()

            // Create the context.
            VelocityProxyContextImpl(tether, plugin, cloud, link, minecraftProxy, entity, logger)
        }
    }
}
