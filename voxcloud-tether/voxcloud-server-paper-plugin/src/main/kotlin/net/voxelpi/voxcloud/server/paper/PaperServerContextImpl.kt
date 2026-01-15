package net.voxelpi.voxcloud.server.paper

import net.voxelpi.voxcloud.cloud.CloudContextImpl
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntitySubscription
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.server.ServerProperties
import net.voxelpi.voxcloud.server.AbstractServerContextImpl
import net.voxelpi.voxcloud.server.adventure.CloudPlayerAudienceHandler
import net.voxelpi.voxcloud.server.api.link.ServerCloudLink
import net.voxelpi.voxcloud.server.instance.ServerInstanceServiceImpl
import net.voxelpi.voxcloud.server.paper.api.PaperServerContext
import net.voxelpi.voxcloud.server.paper.player.PaperServerPlayerServiceImpl
import net.voxelpi.voxcloud.tether.TetherOperationMode
import org.bukkit.Server

class PaperServerContextImpl(
    tether: PaperServerTetherImpl,
    cloud: CloudContextImpl,
    link: ServerCloudLink,
    override val minecraftServer: Server,
    entity: CloudEntitySubscription,
) : AbstractServerContextImpl(tether, InstancePlatform.Server.Paper, entity), PaperServerContext {

    override val playerService: PaperServerPlayerServiceImpl = PaperServerPlayerServiceImpl(tether, tether.plugin, cloud.entityService)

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
            mode: TetherOperationMode,
        ): Result<PaperServerContextImpl> = runCatching {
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
            PaperServerContextImpl(tether, cloud, link, minecraftServer, entity)
        }
    }
}
