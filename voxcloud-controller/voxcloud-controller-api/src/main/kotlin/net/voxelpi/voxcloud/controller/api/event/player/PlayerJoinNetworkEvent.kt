package net.voxelpi.voxcloud.controller.api.event.player

import net.voxelpi.voxcloud.controller.api.player.ControllerCloudPlayer

public class PlayerJoinNetworkEvent(
    override val player: ControllerCloudPlayer,
) : PlayerEvent
