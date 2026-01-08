package net.voxelpi.voxcloud.server.api.instance

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.AsyncCloudInstanceService
import net.voxelpi.voxcloud.cloud.api.util.KeyFilter
import net.voxelpi.voxcloud.cloud.api.util.containsAny
import net.voxelpi.voxcloud.server.api.instance.proxy.ServerProxy
import net.voxelpi.voxcloud.server.api.instance.server.ServerServer
import net.voxelpi.voxcloud.server.api.instance.server.WatchedServerMonitor
import java.util.UUID

public interface ServerInstanceService : AsyncCloudInstanceService {

    public val serverIds: Set<CloudId>

    public val proxyId: CloudId?

    override fun instance(id: CloudId): ServerInstance?

    override fun instance(uniqueId: UUID): ServerInstance?

    override fun instance(name: String): ServerInstance?

    override fun instance(base: String, index: Int): ServerInstance?

    override fun proxy(): ServerProxy?

    override fun server(id: CloudId): ServerServer?

    override fun server(uniqueId: UUID): ServerServer?

    override fun server(name: String): ServerServer?

    override fun server(base: String, index: Int): ServerServer?

    override fun servers(): Map<CloudId, ServerServer>

    public suspend fun createServerMonitor(
        tagFilter: KeyFilter,
        openOnly: Boolean = false,
        descriptor: String = "generic instance server monitor",
    ): Result<WatchedServerMonitor>

    @Deprecated("Use tag filters instead", ReplaceWith("createServerMonitor(tagFilter, openOnly)"), DeprecationLevel.ERROR)
    public suspend fun createServerMonitor(watchedTags: Collection<Key>, openOnly: Boolean = false): WatchedServerMonitor {
        return createServerMonitor(containsAny(watchedTags), openOnly).getOrThrow()
    }
}
