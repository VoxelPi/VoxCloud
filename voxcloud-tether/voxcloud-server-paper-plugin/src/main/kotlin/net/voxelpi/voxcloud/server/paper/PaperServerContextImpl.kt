package net.voxelpi.voxcloud.server.paper

import net.voxelpi.voxcloud.cloud.CloudContextImpl
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategories
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntitySubscription
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.server.ServerProperties
import net.voxelpi.voxcloud.server.AbstractServerContextImpl
import net.voxelpi.voxcloud.server.adventure.CloudPlayerAudienceHandler
import net.voxelpi.voxcloud.server.api.link.ServerCloudLink
import net.voxelpi.voxcloud.server.instance.ServerInstanceServiceImpl
import net.voxelpi.voxcloud.server.paper.api.PaperServerContext
import net.voxelpi.voxcloud.server.paper.player.PaperServerCloudPlayerServiceImpl
import org.bukkit.Server

class PaperServerContextImpl(
    tether: PaperServerTetherImpl,
    cloud: CloudContextImpl,
    link: ServerCloudLink,
    override val minecraftServer: Server,
    override val entity: CloudEntitySubscription,
) : AbstractServerContextImpl(tether, InstancePlatform.Server.Paper), PaperServerContext {

    override val playerService: PaperServerCloudPlayerServiceImpl = PaperServerCloudPlayerServiceImpl(tether, tether.plugin, cloud.entityService)

    override val instanceService: ServerInstanceServiceImpl = ServerInstanceServiceImpl(cloud.entityService, this)

    override val cloudPlayerAudienceHandler: CloudPlayerAudienceHandler = CloudPlayerAudienceHandler(link, playerService)

    companion object {

        /**
         * Creates a new velocity proxy context.
         */
        suspend fun create(
            tether: PaperServerTetherImpl,
            cloud: CloudContextImpl,
            link: ServerCloudLink,
            minecraftServer: Server,
        ): Result<PaperServerContextImpl> = runCatching {
            // Load the cloud entity of this proxy.
            val entity = cloud.entityService.subscribeToEntity(CloudEntityCategories.SERVER, tether.id).getOrThrow()
                ?: throw IllegalStateException("Unable to load tether server cloud data ${tether.id}")

            // Update entity properties.
            entity.properties.modify {
                this[ServerProperties.MAX_PLAYER_COUNT] = minecraftServer.maxPlayers
            }

            // Create the context.
            PaperServerContextImpl(tether, cloud, link, minecraftServer, entity)
        }
    }
}
