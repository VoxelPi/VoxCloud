package net.voxelpi.voxcloud.server.fabric

import net.minecraft.server.MinecraftServer
import net.voxelpi.voxcloud.cloud.CloudContextImpl
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategories
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntitySubscription
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.server.ServerProperties
import net.voxelpi.voxcloud.server.AbstractServerContextImpl
import net.voxelpi.voxcloud.server.adventure.CloudPlayerAudienceHandler
import net.voxelpi.voxcloud.server.api.link.ServerCloudLink
import net.voxelpi.voxcloud.server.fabric.api.FabricServerContext
import net.voxelpi.voxcloud.server.fabric.player.FabricServerCloudPlayerServiceImpl
import net.voxelpi.voxcloud.server.instance.ServerInstanceServiceImpl

class FabricServerContextImpl(
    tether: FabricServerTetherImpl,
    cloud: CloudContextImpl,
    link: ServerCloudLink,
    val minecraftServer: MinecraftServer,
    override val entity: CloudEntitySubscription,
) : AbstractServerContextImpl(tether, InstancePlatform.Server.Fabric), FabricServerContext {

    override val playerService: FabricServerCloudPlayerServiceImpl = FabricServerCloudPlayerServiceImpl(tether, minecraftServer, cloud.entityService)

    override val instanceService: ServerInstanceServiceImpl = ServerInstanceServiceImpl(cloud.entityService, this)

    override val cloudPlayerAudienceHandler: CloudPlayerAudienceHandler = CloudPlayerAudienceHandler(link, playerService)

    companion object {

        /**
         * Creates a new velocity proxy context.
         */
        suspend fun create(
            tether: FabricServerTetherImpl,
            cloud: CloudContextImpl,
            link: ServerCloudLink,
            minecraftServer: MinecraftServer,
        ): Result<FabricServerContextImpl> = runCatching {
            // Load the cloud entity of this proxy.
            val entity = cloud.entityService.subscribeToEntity(CloudEntityCategories.SERVER, tether.id).getOrThrow()
                ?: throw IllegalStateException("Unable to load tether server cloud data ${tether.id}")

            // Update entity properties.
            entity.properties.modify {
                this[ServerProperties.MAX_PLAYER_COUNT] = minecraftServer.maxPlayers
            }

            // Create the context.
            FabricServerContextImpl(tether, cloud, link, minecraftServer, entity)
        }
    }
}
