package net.voxelpi.voxcloud.cloud.api.entity.event

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.CloudId

public sealed interface TagIndexEvents {

    public val tag: Key

    @JvmRecord
    public data class AddEntity(
        override val tag: Key,
        val addedEntity: CloudId,
    ) : TagIndexEvents

    @JvmRecord
    public data class RemoveEntity(
        override val tag: Key,
        val removedEntity: CloudId,
    ) : TagIndexEvents

    @JvmRecord
    public data class UpdateEntities(
        override val tag: Key,
        val afterEntities: Set<CloudId>,
    ) : TagIndexEvents
}
