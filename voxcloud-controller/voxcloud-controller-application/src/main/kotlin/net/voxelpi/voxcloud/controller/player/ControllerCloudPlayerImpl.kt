package net.voxelpi.voxcloud.controller.player

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategories
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityService
import net.voxelpi.voxcloud.cloud.api.entity.monitor.CloudEntitySubscription
import net.voxelpi.voxcloud.cloud.api.player.PlayerProperties
import net.voxelpi.voxcloud.cloud.player.CloudPlayerImpl
import net.voxelpi.voxcloud.controller.ControllerImpl
import net.voxelpi.voxcloud.controller.api.player.ControllerCloudPlayer
import net.voxelpi.voxcloud.controller.instance.proxy.ControllerProxyImpl
import net.voxelpi.voxcloud.controller.instance.server.ControllerServerImpl

class ControllerCloudPlayerImpl private constructor(
    override val entity: CloudEntitySubscription,
) : ControllerCloudPlayer, CloudPlayerImpl {

    override val proxy: ControllerProxyImpl
        get() = ControllerImpl.instanceService.proxy()!!

    override val server: ControllerServerImpl?
        get() {
            val serverId = properties[PlayerProperties.SERVER] ?: return null
            return ControllerImpl.instanceService.server(serverId)
        }

    internal fun cleanup() {
        entity.close()
    }

    companion object {

        suspend fun load(id: CloudId, entityService: CloudEntityService): Result<ControllerCloudPlayerImpl?> = runCatching {
            // Load the players' cloud entity.
            val entity = entityService.subscribeToEntity(CloudEntityCategories.PLAYER, id).getOrThrow()
                ?: return@runCatching null

            // Create and return the controller player instance.
            ControllerCloudPlayerImpl(entity)
        }
    }
}
