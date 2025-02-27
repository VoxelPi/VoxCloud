package net.voxelpi.voxcloud.cloud.api.instance

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.proxy.CloudProxy
import net.voxelpi.voxcloud.cloud.api.instance.server.CloudServer
import java.util.UUID

/**
 * Manages all instances of the cloud.
 */
public interface CloudInstanceService {

    /**
     * Returns the instance with the given [id], or null if no such instance exists.
     */
    public fun instance(id: CloudId): CloudInstance?

    /**
     * Returns the instance with the given [uniqueId], or null if no such instance exists.
     */
    public fun instance(uniqueId: UUID): CloudInstance?

    /**
     * Returns the instance with the given [name], or null if no such instance exists.
     */
    public fun instance(name: String): CloudInstance?

    /**
     * Returns the instance with the given [base] and [index], or null if no such instance exists.
     */
    public fun instance(base: String, index: Int): CloudInstance?

    /**
     * Returns all currently registered instances.
     */
    public fun instances(): Collection<CloudInstance>

    /**
     * Returns the ids of all currently registered instances.
     */
    public fun instanceIds(): Collection<CloudId>

    /**
     * Returns the number of currently registered instances.
     */
    public fun instanceCount(): Int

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
     * Returns all servers that are tagged with the given [tags]
     */
    public fun findAllServers(tags: Set<Key>): Collection<CloudServer>

    /**
     * Returns a servers that is tagged with the given [tags]
     */
    public fun findAnyServer(tags: Set<Key>): CloudServer?

    /**
     * Returns all currently registered servers.
     */
    public fun servers(): Collection<CloudServer>

    /**
     * Returns the ids of all currently registered server.
     */
    public fun serverIds(): Collection<CloudId>

    /**
     * Returns the number of currently registered servers.
     */
    public fun serverCount(): Int
}
