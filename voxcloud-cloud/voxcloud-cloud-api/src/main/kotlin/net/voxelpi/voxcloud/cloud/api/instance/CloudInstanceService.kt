package net.voxelpi.voxcloud.cloud.api.instance

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.proxy.CloudProxy
import net.voxelpi.voxcloud.cloud.api.instance.server.CloudServer

public interface CloudInstanceService {

    public fun instance(id: CloudId): CloudInstance?

    public fun proxy(): CloudProxy

    public fun servers(): Collection<CloudServer>

    public fun server(groupId: String, index: Int): CloudServer?
}
