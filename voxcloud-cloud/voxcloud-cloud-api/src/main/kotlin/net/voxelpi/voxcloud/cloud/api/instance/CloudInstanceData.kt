package net.voxelpi.voxcloud.cloud.api.instance

import net.voxelpi.voxcloud.cloud.api.CloudId
import java.net.InetSocketAddress
import java.util.UUID

public interface CloudInstanceData {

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
     * The unique id of the instance.
     */
    public val uniqueId: UUID
        get() = id.uniqueId

    /**
     * The address of the instance.
     */
    public val address: InetSocketAddress
}
