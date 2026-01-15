package net.voxelpi.voxcloud.server.fabric

import net.minecraft.server.MinecraftServer
import net.voxelpi.voxcloud.cloud.CloudContextImpl
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntitySubscription
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.server.ServerProperties
import net.voxelpi.voxcloud.server.AbstractServerContextImpl
import net.voxelpi.voxcloud.server.adventure.CloudPlayerAudienceHandler
import net.voxelpi.voxcloud.server.api.link.ServerCloudLink
import net.voxelpi.voxcloud.server.fabric.api.FabricServerContext
import net.voxelpi.voxcloud.server.fabric.player.FabricServerPlayerServiceImpl
import net.voxelpi.voxcloud.server.instance.ServerInstanceServiceImpl
import net.voxelpi.voxcloud.tether.TetherOperationMode

class FabricServerContextImpl(
    tether: FabricServerTetherImpl,
    cloud: CloudContextImpl,
    link: ServerCloudLink,
    val minecraftServer: MinecraftServer,
    entity: CloudEntitySubscription,
) : AbstractServerContextImpl(tether, InstancePlatform.Server.Fabric, entity), FabricServerContext {

    override val playerService: FabricServerPlayerServiceImpl = FabricServerPlayerServiceImpl(tether, minecraftServer, cloud.entityService)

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
            mode: TetherOperationMode,
        ): Result<FabricServerContextImpl> = runCatching {
            // Acquire the server cloud entity.
            val entity = acquireServerEntity(
                tether.id,
                cloud.entityService,
                mode,
                {
                    this[ServerProperties.MAX_PLAYER_COUNT] = minecraftServer.maxPlayers
                    if (mode is TetherOperationMode.External) {
                        this[ServerProperties.PORT] = minecraftServer.port
                    }
                },
            ).getOrThrow()

            // Create the context.
            FabricServerContextImpl(tether, cloud, link, minecraftServer, entity)
        }
    }
}
