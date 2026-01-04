package net.voxelpi.voxcloud.cloud.api.controller

import net.kyori.adventure.key.Key

public object ControllerTags {

    /**
     * Tag that indicates if a controller is a controller.
     * Every controller has this tag.
     */
    public val CONTROLLER: Key = Key.key("voxcloud", "controller")
}
