package net.voxelpi.voxcloud.controller.api.event.instance

import net.voxelpi.voxcloud.cloud.api.entity.tag.state.TagSetState
import net.voxelpi.voxcloud.controller.api.instance.ControllerInstance

/**
 * Fired after the tag set of an instance changes.
 */
public data class InstanceTagSetUpdateEvent(
    override val instance: ControllerInstance,
    val oldTags: TagSetState,
    val newTagSet: TagSetState,
) : InstanceEvent
