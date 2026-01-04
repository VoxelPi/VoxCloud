package net.voxelpi.voxcloud.cloud.api.entity

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.property.AsyncPropertyMapView
import net.voxelpi.voxcloud.cloud.api.entity.tag.AsyncTagSetView
import java.util.UUID

public interface AsyncCloudEntityView {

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
    public val properties: AsyncPropertyMapView

    /**
     * The tags of the entity.
     */
    public val tags: AsyncTagSetView
}
