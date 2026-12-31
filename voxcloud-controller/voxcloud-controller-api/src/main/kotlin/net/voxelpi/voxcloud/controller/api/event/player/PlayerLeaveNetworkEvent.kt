package net.voxelpi.voxcloud.controller.api.event.player

import net.voxelpi.voxcloud.controller.api.player.ControllerCloudPlayer

public data class PlayerLeaveNetworkEvent(
    override val player: ControllerCloudPlayer,
) : PlayerEvent
