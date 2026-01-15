package net.voxelpi.voxcloud.cloud.api.instance

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.proxy.CloudProxy
import net.voxelpi.voxcloud.cloud.api.instance.server.CloudServer
import net.voxelpi.voxcloud.cloud.api.util.KeyFilter
import java.util.UUID

/**
 * Manages all instances of the cloud.
 */
public interface CloudInstanceService {

    /**
     * Returns the proxy instance.
     */
    public fun proxy(): CloudProxy?

    /**
     * Returns the server with the given [id], or null if no such server exists.
     */
    public fun server(id: CloudId): CloudServer?

    /**
     * Returns the server with the given [uniqueId], or null if no such server exists.
     */
    public fun server(uniqueId: UUID): CloudServer?

    /**
     * Returns the server with the given [name], or null if no such server exists.
     */
    public fun server(name: String): CloudServer?

    /**
     * Returns the server with the given [base] and [index], or null if no such server exists.
     */
    public fun server(base: String, index: Int): CloudServer?

    /**
     * Returns all currently registered servers.
     */
    public fun servers(): Map<CloudId, CloudServer>

    /**
     * Returns the ids of all currently registered server.
     */
    public fun serverIds(): Set<CloudId>

    /**
     * Returns the number of currently registered servers.
     */
    public fun serverCount(): Int

    /**
     * Returns all servers whose tags match the given [tagFilter].
     */
    public fun filterServers(tagFilter: KeyFilter): Collection<CloudServer>

    /**
     * Selects a random server whose tags match the given [tagFilter].
     * If no such server exists, null is returned.
     */
    public fun selectServer(tagFilter: KeyFilter): CloudServer?

    /**
     * Returns all servers that are tagged with the given [tags]
     */
    @Deprecated("Use filterServers() instead for complex filters", ReplaceWith("filterServers()"), level = DeprecationLevel.ERROR)
    public fun findAllServers(tags: Set<Key>): Collection<CloudServer>

    /**
     * Returns a servers that is tagged with the given [tags]
     */
    @Deprecated("Use selectServer() instead for complex filters", ReplaceWith("selectServer()"), level = DeprecationLevel.ERROR)
    public fun findAnyServer(tags: Set<Key>): CloudServer?
}
