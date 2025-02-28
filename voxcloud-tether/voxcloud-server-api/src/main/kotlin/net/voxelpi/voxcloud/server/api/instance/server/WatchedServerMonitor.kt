package net.voxelpi.voxcloud.server.api.instance.server

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.CloudId
import java.util.UUID

/**
 * A server monitor.
 * Keeps track of servers in the cloud that match a given predicated.
 */
public interface WatchedServerMonitor {

    /**
     * Callback that is invoked when a new server starts to being tracked.
     */
    public var onServerAdd: (WatchedServer) -> Unit

    /**
     * Callback that is invoked when a tracked server is updated.
     */
    public var onServerUpdate: (server: WatchedServer) -> Unit

    /**
     * Callback that is invoked when a tracked server is stopped being tracked.
     */
    public var onServerRemove: (WatchedServer) -> Unit

    public val watchedTags: Set<Key>

    public fun isWatched(id: CloudId): Boolean

    public fun server(id: CloudId): WatchedServer?

    public fun server(uniqueId: UUID): WatchedServer?

    public fun server(name: String): WatchedServer?

    public fun servers(): Collection<WatchedServer>

    public fun serverCount(): Int

    public fun close()
}
