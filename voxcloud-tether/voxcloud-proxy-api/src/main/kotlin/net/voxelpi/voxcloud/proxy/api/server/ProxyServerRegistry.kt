package net.voxelpi.voxcloud.proxy.api.server

import net.voxelpi.voxcloud.cloud.api.CloudId

public interface ProxyServerRegistry {

    public fun isRegistered(id: CloudId): Boolean

    public fun serverNameFromId(id: CloudId): String?

    public fun serverIdFromName(name: String): CloudId?
}
