package net.voxelpi.voxcloud.cloud.api.instance

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.storage.property.AsyncPropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.tag.AsyncTagSet

/**
 * An async view of an instance of the cloud.
 */
public interface AsyncCloudInstance {

    /**
     * The id of the instance.
     */
    public val id: CloudId

    /**
     * The name of the instance.
     */
    public val name: String
        get() = id.name

    /**
     * The properties of the instance.
     */
    public val properties: AsyncPropertyMap

    /**
     * The tags of the instance.
     */
    public val tags: AsyncTagSet

    /**
     * The platform of the instance.
     */
    public suspend fun platform(): InstancePlatform
}
