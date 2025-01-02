package net.voxelpi.voxcloud.tether.api.instance

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstance
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstanceService
import net.voxelpi.voxcloud.cloud.api.instance.proxy.CloudProxy
import net.voxelpi.voxcloud.cloud.api.instance.server.CloudServer
import java.util.UUID

public interface TetherInstanceService : CloudInstanceService {

    /**
     * Returns the instance with the given [id], or null if no such instance exists.
     */
    public suspend fun instance(id: CloudId): CloudInstance?

    /**
     * Returns the instance with the given [uniqueId], or null if no such instance exists.
     */
    public suspend fun instance(uniqueId: UUID): CloudInstance?

    /**
     * Returns all currently registered instances.
     */
    public suspend fun instances(): Collection<CloudInstance>

    /**
     * Returns the number of currently registered instances.
     */
    public suspend fun instanceCount(): Int

    /**
     * Returns the proxy instance.
     */
    public suspend fun proxy(): CloudProxy

    /**
     * Returns the server with the given [id], or null if no such server exists.
     */
    public suspend fun server(id: CloudId): CloudServer?

    /**
     * Returns the server with the given [uniqueId], or null if no such server exists.
     */
    public suspend fun server(uniqueId: UUID): CloudServer?

    /**
     * Returns the server with the given [name], or null if no such server exists.
     */
    public suspend fun server(name: String): CloudServer?

    /**
     * Returns the server with the given [base] and [index], or null if no such server exists.
     */
    public suspend fun server(base: String, index: Int): CloudServer?

    /**
     * Returns all currently registered servers.
     */
    public suspend fun servers(): Collection<CloudServer>

    /**
     * Returns the number of currently registered servers.
     */
    public suspend fun serverCount(): Int
}
