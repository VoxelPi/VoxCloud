package net.voxelpi.voxcloud.cloud.api.instance

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.storage.property.MutablePropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.tag.MutableTagSet

/**
 * An instance of the cloud.
 */
public interface CloudInstance {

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
     * The platform of the instance.
     */
    public val platform: InstancePlatform

    /**
     * The properties of the instance.
     */
    public val properties: MutablePropertyMap

    /**
     * The tags of the instance.
     */
    public val tags: MutableTagSet
}
