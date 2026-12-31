package net.voxelpi.voxcloud.controller.api.event.player

import net.voxelpi.voxcloud.cloud.api.entity.tag.state.TagSetState
import net.voxelpi.voxcloud.controller.api.player.ControllerCloudPlayer

/**
 * Fired after the tag set of a player changes.
 */
public data class PlayerTagSetUpdateEvent(
    override val player: ControllerCloudPlayer,
    val oldTags: TagSetState,
    val newTagSet: TagSetState,
) : PlayerEvent
