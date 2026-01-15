package net.voxelpi.voxcloud.controller.api.instance

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstanceService
import net.voxelpi.voxcloud.controller.api.instance.proxy.ControllerProxy
import net.voxelpi.voxcloud.controller.api.instance.server.ControllerServer
import net.voxelpi.voxcloud.controller.api.instance.server.ControllerServerTemplate
import java.util.UUID

public interface ControllerInstanceService : CloudInstanceService {

    /**
     * Returns the instance with the given [id], or null if no such instance exists.
     */
    public fun instance(id: CloudId): ControllerInstance?

    /**
     * Returns the instance with the given [uniqueId], or null if no such instance exists.
     */
    public fun instance(uniqueId: UUID): ControllerInstance?

    /**
     * Returns the instance with the given [name], or null if no such instance exists.
     */
    public fun instance(name: String): ControllerInstance?

    /**
     * Returns the instance with the given [base] and [index], or null if no such instance exists.
     */
    public fun instance(base: String, index: Int): ControllerInstance?

    public fun instances(): Map<CloudId, ControllerInstance>

    public fun instanceIds(): Set<CloudId>

    public fun instanceCount(): Int

    override fun proxy(): ControllerProxy?

    override fun server(id: CloudId): ControllerServer?

    override fun server(uniqueId: UUID): ControllerServer?

    override fun server(name: String): ControllerServer?

    override fun server(base: String, index: Int): ControllerServer?

    override fun servers(): Map<CloudId, ControllerServer>

    override fun findAllServers(tags: Set<Key>): Collection<ControllerServer>

    override fun findAnyServer(tags: Set<Key>): ControllerServer?

    override fun serverCount(): Int

    /**
     * Creates and registers a new server instance using the given [template].
     * If [name] is non-null, that name is used for the cloud id of the server, otherwise the name is based on the template id.
     */
    public suspend fun createServer(template: ControllerServerTemplate, name: String? = null): Result<ControllerServer>
}
