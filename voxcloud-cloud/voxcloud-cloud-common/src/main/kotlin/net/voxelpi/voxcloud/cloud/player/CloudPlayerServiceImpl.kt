package net.voxelpi.voxcloud.cloud.player

import net.voxelpi.mclib.api.profile.MinecraftIdentity
import net.voxelpi.voxcloud.cloud.api.player.CloudPlayerService
import java.util.UUID

interface CloudPlayerServiceImpl : CloudPlayerService {

    override fun player(uniqueId: UUID): CloudPlayerImpl?

    override fun player(username: String): CloudPlayerImpl?

    override fun players(): Collection<CloudPlayerImpl>

    override fun playerIdentities(): Set<MinecraftIdentity> {
        return players().map(CloudPlayerImpl::minecraftIdentity).toSet()
    }
}
