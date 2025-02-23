package net.voxelpi.voxcloud.controller.player

import net.voxelpi.voxcloud.cloud.api.player.CloudPlayer
import net.voxelpi.voxcloud.cloud.player.CloudPlayerServiceImpl
import net.voxelpi.voxcloud.controller.api.player.ControllerCloudPlayerService
import java.util.UUID

class ControllerCloudPlayerServiceImpl : ControllerCloudPlayerService, CloudPlayerServiceImpl {

    override fun isOnline(uniqueId: UUID): Boolean {
        TODO("Not yet implemented")
    }

    override fun isOnline(username: String): Boolean {
        TODO("Not yet implemented")
    }

    override fun player(uniqueId: UUID): CloudPlayer? {
        TODO("Not yet implemented")
    }

    override fun player(username: String): CloudPlayer? {
        TODO("Not yet implemented")
    }

    override fun players(): Collection<CloudPlayer> {
        TODO("Not yet implemented")
    }
}
