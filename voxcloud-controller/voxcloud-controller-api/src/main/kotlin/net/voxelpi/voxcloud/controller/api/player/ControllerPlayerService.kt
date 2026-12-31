package net.voxelpi.voxcloud.controller.api.player

import net.kyori.adventure.identity.Identified
import net.voxelpi.event.EventScopeProvider
import net.voxelpi.voxcloud.cloud.api.player.CloudPlayerService
import java.util.UUID

public interface ControllerPlayerService : CloudPlayerService, EventScopeProvider {

    override fun player(uniqueId: UUID): ControllerCloudPlayer?

    override fun player(username: String): ControllerCloudPlayer?

    override fun player(identity: Identified): ControllerCloudPlayer?

    override fun players(): Collection<ControllerCloudPlayer>
}
