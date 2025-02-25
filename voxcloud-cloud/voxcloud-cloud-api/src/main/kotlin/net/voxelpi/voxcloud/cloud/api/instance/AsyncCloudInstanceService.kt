package net.voxelpi.voxcloud.cloud.api.instance

import kotlinx.coroutines.flow.Flow
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.proxy.AsyncCloudProxy
import net.voxelpi.voxcloud.cloud.api.instance.server.AsyncCloudServer
import java.util.UUID

public interface AsyncCloudInstanceService {

    /**
     * Returns the instance with the given [id], or null if no such instance exists.
     */
    public suspend fun instance(id: CloudId): AsyncCloudInstance?

    /**
     * Returns the instance with the given [uniqueId], or null if no such instance exists.
     */
    public suspend fun instance(uniqueId: UUID): AsyncCloudInstance?

    /**
     * Returns the instance with the given [name], or null if no such instance exists.
     */
    public suspend fun instance(name: String): AsyncCloudInstance?

    /**
     * Returns the instance with the given [base] and [index], or null if no such instance exists.
     */
    public suspend fun instance(base: String, index: Int): AsyncCloudInstance?

    /**
     * Returns all currently registered instances.
     */
    public fun instances(): Flow<AsyncCloudInstance>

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
    public suspend fun proxy(): AsyncCloudProxy?

    /**
     * Returns the server with the given [id], or null if no such server exists.
     */
    public suspend fun server(id: CloudId): AsyncCloudServer?

    /**
     * Returns the server with the given [uniqueId], or null if no such server exists.
     */
    public suspend fun server(uniqueId: UUID): AsyncCloudServer?

    /**
     * Returns the server with the given [name], or null if no such server exists.
     */
    public suspend fun server(name: String): AsyncCloudServer?

    /**
     * Returns the server with the given [base] and [index], or null if no such server exists.
     */
    public suspend fun server(base: String, index: Int): AsyncCloudServer?

    /**
     * Returns all currently registered servers.
     */
    public fun servers(): Flow<AsyncCloudServer>

    /**
     * Returns the ids of all currently registered server.
     */
    public fun serverIds(): Collection<CloudId>

    /**
     * Returns the number of currently registered servers.
     */
    public fun serverCount(): Int
}
