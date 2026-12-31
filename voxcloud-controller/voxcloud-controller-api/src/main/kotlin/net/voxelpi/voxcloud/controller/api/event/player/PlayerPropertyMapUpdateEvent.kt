package net.voxelpi.voxcloud.controller.api.event.player

import net.voxelpi.voxcloud.cloud.api.entity.property.state.PropertyMapState
import net.voxelpi.voxcloud.controller.api.player.ControllerCloudPlayer

/**
 * Fired after the property map of a player changes.
 */
public data class PlayerPropertyMapUpdateEvent(
    override val player: ControllerCloudPlayer,
    val oldProperties: PropertyMapState,
    val newPropertyMap: PropertyMapState,
) : PlayerEvent
