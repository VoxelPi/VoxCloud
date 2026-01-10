package net.voxelpi.voxcloud.cloud.api.entity

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.property.AsyncPropertyMapView
import net.voxelpi.voxcloud.cloud.api.entity.property.PropertyMapView
import net.voxelpi.voxcloud.cloud.api.entity.state.CloudEntityState
import net.voxelpi.voxcloud.cloud.api.entity.state.MutableCloudEntityState
import net.voxelpi.voxcloud.cloud.api.entity.tag.AsyncTagSetView
import net.voxelpi.voxcloud.cloud.api.entity.tag.TagSetView
import java.util.UUID

public interface CloudEntityView {

    /**
     * The cloud id of the entity.
     */
    public val id: CloudId

    /**
     * The category of the entity.
     */
    public val category: CloudEntityCategory

    /**
     * The unique id of the entity.
     */
    public val uniqueId: UUID
        get() = id.uniqueId

    /**
     * The name of the entity.
     */
    public val name: String
        get() = id.name

    /**
     * The properties of the entity.
     */
    public val properties: PropertyMapView

    /**
     * The tags of the entity.
     */
    public val tags: TagSetView

    /**
     * Creates a copy of the entities current state.
     */
    public fun entityState(): CloudEntityState {
        return MutableCloudEntityState(id, category, properties.state().mutableCopy(), tags.state().mutableCopy())
    }

    /**
     * Returns an async api instance of this cloud entity view.
     */
    public fun async(): AsyncCloudEntityView {
        return AsyncAdapter(this)
    }

    private class AsyncAdapter(
        val entity: CloudEntityView,
    ) : AsyncCloudEntityView {

        override val id: CloudId
            get() = entity.id

        override val category: CloudEntityCategory
            get() = entity.category

        override val properties: AsyncPropertyMapView
            get() = entity.properties.async()

        override val tags: AsyncTagSetView
            get() = entity.tags.async()
    }
}
