package net.voxelpi.voxcloud.controller.api.event.player

import net.voxelpi.voxcloud.controller.api.event.ControllerEvent
import net.voxelpi.voxcloud.controller.api.player.ControllerCloudPlayer

public interface PlayerEvent : ControllerEvent {

    /**
     * The affected player.
     */
    public val player: ControllerCloudPlayer
}
