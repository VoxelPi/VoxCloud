package net.voxelpi.voxcloud.cloud.api.instance

import net.voxelpi.voxcloud.cloud.api.CloudId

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
}
