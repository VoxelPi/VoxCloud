package net.voxelpi.voxcloud.cloud.api.entity.event

import net.voxelpi.voxcloud.cloud.api.entity.CloudEntity
import net.voxelpi.voxcloud.cloud.api.entity.property.state.PropertyMapState
import net.voxelpi.voxcloud.cloud.api.entity.tag.state.TagSetState

/**
 * Events that are fired whenever the state of an entity changes.
 */
public sealed interface CloudEntityStateEvents {

    /**
     * The entity that had its state changed.
     */
    public val entity: CloudEntity

    /**
     * An event that is fired whenever the property map of an entity is modified.
     * @property before The state of the property map before the modification.
     * @property after The state of the property map after the modification.
     */
    @JvmRecord
    public data class PropertyMapUpdate(
        override val entity: CloudEntity,
        val before: PropertyMapState,
        val after: PropertyMapState,
    ) : CloudEntityStateEvents

    /**
     * An event that is fired whenever the tag set of an entity is modified.
     * @property before The state of the tag set before the modification.
     * @property after The state of the tag set after the modification.
     */
    @JvmRecord
    public data class TagSetUpdate(
        override val entity: CloudEntity,
        val before: TagSetState,
        val after: TagSetState,
    ) : CloudEntityStateEvents
}
