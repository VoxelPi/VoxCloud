package net.voxelpi.voxcloud.proxy.velocity

import com.velocitypowered.api.proxy.ProxyServer
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import net.voxelpi.voxcloud.cloud.CloudContextImpl
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategories
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntitySubscription
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.proxy.ProxyProperties
import net.voxelpi.voxcloud.cloud.instance.proxy.InternalProxyProperties
import net.voxelpi.voxcloud.proxy.AbstractProxyContextImpl
import net.voxelpi.voxcloud.proxy.instance.ProxyInstanceServiceImpl
import net.voxelpi.voxcloud.proxy.link.RabbitMQProxyCloudLink
import net.voxelpi.voxcloud.proxy.player.ProxyPlayerQueueService
import net.voxelpi.voxcloud.proxy.velocity.api.VelocityProxyContext
import net.voxelpi.voxcloud.proxy.velocity.player.VelocityProxyPlayerServiceImpl
import net.voxelpi.voxcloud.proxy.velocity.server.VelocityServerAdapterServiceImpl

class VelocityProxyContextImpl private constructor(
    override val tether: VelocityProxyTetherImpl,
    plugin: VelocityProxyTetherPlugin,
    cloud: CloudContextImpl,
    link: RabbitMQProxyCloudLink,
    val minecraftProxy: ProxyServer,
    override val entity: CloudEntitySubscription,
) : AbstractProxyContextImpl(tether, InstancePlatform.Proxy.Velocity), VelocityProxyContext {

    override val playerService: VelocityProxyPlayerServiceImpl = VelocityProxyPlayerServiceImpl(tether, minecraftProxy, plugin, link, cloud.userService.dataStorage)

    override val instanceService: ProxyInstanceServiceImpl = runBlocking { ProxyInstanceServiceImpl.create(cloud.entityService, this@VelocityProxyContextImpl, tether.logger).getOrThrow() }

    override val joinQueueService: ProxyPlayerQueueService = runBlocking { ProxyPlayerQueueService.create(cloud.entityService, playerService, properties[InternalProxyProperties.JOIN_QUEUES]!!).getOrThrow() }

    override val serverAdapterService: VelocityServerAdapterServiceImpl = VelocityServerAdapterServiceImpl(tether, minecraftProxy, instanceService, link, tether.logger)

    private val pingService: PingService = PingService(minecraftProxy, plugin, properties[InternalProxyProperties.PING_RESPONSE]!!)

    init {
        // Load services
        playerService.resourcePackSource = properties[InternalProxyProperties.RESOURCE_PACK]!!
        playerService.tabList = properties[InternalProxyProperties.TAB_LIST]!!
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

    override fun cleanup() {
        super.cleanup()
        entity.close()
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
        ): Result<VelocityProxyContextImpl> = runCatching {
            // Load the cloud entity of this proxy.
            val entity = cloud.entityService.subscribeToEntity(CloudEntityCategories.PROXY).getOrThrow()
                ?: throw IllegalStateException("Unable to load tether proxy cloud data of proxy '${tether.id}'")

            // Update entity properties.
            entity.properties.modify {
                this[ProxyProperties.MAX_PLAYER_COUNT] = this[InternalProxyProperties.PING_RESPONSE]!!.maxPlayers
            }

            // Create the context.
            VelocityProxyContextImpl(tether, plugin, cloud, link, minecraftProxy, entity)
        }
    }
}
