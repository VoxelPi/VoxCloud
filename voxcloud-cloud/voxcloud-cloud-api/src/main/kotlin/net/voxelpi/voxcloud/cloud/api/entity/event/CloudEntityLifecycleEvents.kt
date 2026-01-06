package net.voxelpi.voxcloud.cloud.api.entity.event

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntity
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategory

/**
 * Events that are fired whenever entities are created / destroyed.
 */
public sealed interface CloudEntityLifecycleEvents {

    /**
     * The category of the affected entity.
     */
    public val entityCategory: CloudEntityCategory

    /**
     * The id of the affected entity.
     */
    public val entityId: CloudId

    /**
     * An event that is fired when a new entity is created.
     */
    public sealed interface Created : CloudEntityLifecycleEvents {

        @JvmRecord
        public data class Tracked(
            val entity: CloudEntity,
        ) : Created {

            override val entityCategory: CloudEntityCategory
                get() = entity.category

            override val entityId: CloudId
                get() = entity.id
        }

        @JvmRecord
        public data class Untracked(
            override val entityCategory: CloudEntityCategory,
            override val entityId: CloudId,
        ) : Created
    }

    /**
     * An event that is fired when an entity is destroyed.
     */
    public sealed interface Destroyed : CloudEntityLifecycleEvents {

        @JvmRecord
        public data class Tracked(
            val entity: CloudEntity,
        ) : Destroyed {

            override val entityCategory: CloudEntityCategory
                get() = entity.category

            override val entityId: CloudId
                get() = entity.id
        }

        @JvmRecord
        public data class Untracked(
            override val entityCategory: CloudEntityCategory,
            override val entityId: CloudId,
        ) : Destroyed
    }
}
