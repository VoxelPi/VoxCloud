package net.voxelpi.voxcloud.cloud.api.entity.event

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntity
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategory

public sealed interface CloudEntityCreateEvent : CloudEntityEvent {

    @JvmRecord
    public data class Tracked(
        val entity: CloudEntity,
    ) : CloudEntityCreateEvent {

        override val entityCategory: CloudEntityCategory
            get() = entity.category

        override val entityId: CloudId
            get() = entity.id
    }

    @JvmRecord
    public data class Untracked(
        override val entityCategory: CloudEntityCategory,
        override val entityId: CloudId,
    ) : CloudEntityCreateEvent
}
