package net.voxelpi.voxcloud.cloud.player

import net.kyori.adventure.identity.Identified
import net.voxelpi.mclib.api.profile.MinecraftIdentity
import net.voxelpi.voxcloud.cloud.api.player.CloudPlayerService
import java.util.UUID

interface AbstractCloudPlayerServiceImpl : CloudPlayerService {

    override fun player(uniqueId: UUID): AbstractCloudPlayerImpl?

    override fun player(username: String): AbstractCloudPlayerImpl?

    override fun player(identity: Identified): AbstractCloudPlayerImpl?

    override fun players(): Collection<AbstractCloudPlayerImpl>

    override fun playerIdentities(): Set<MinecraftIdentity> {
        return players().map(AbstractCloudPlayerImpl::minecraftIdentity).toSet()
    }
}
