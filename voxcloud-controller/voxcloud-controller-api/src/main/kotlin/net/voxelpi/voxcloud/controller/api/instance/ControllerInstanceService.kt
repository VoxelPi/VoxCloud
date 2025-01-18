package net.voxelpi.voxcloud.controller.api.instance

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

    /**
     * Returns all currently registered instances.
     */
    public fun instances(): Collection<ControllerInstance>

    /**
     * Returns the number of currently registered instances.
     */
    public fun instanceCount(): Int

    /**
     * Returns the proxy instance.
     */
    public fun proxy(): ControllerProxy?

    /**
     * Returns the server with the given [id], or null if no such server exists.
     */
    public fun server(id: CloudId): ControllerServer?

    /**
     * Returns the server with the given [uniqueId], or null if no such server exists.
     */
    public fun server(uniqueId: UUID): ControllerServer?

    /**
     * Returns the server with the given [name], or null if no such server exists.
     */
    public fun server(name: String): ControllerServer?

    /**
     * Returns the server with the given [base] and [index], or null if no such server exists.
     */
    public fun server(base: String, index: Int): ControllerServer?

    /**
     * Returns all currently registered servers.
     */
    public fun servers(): Collection<ControllerServer>

    /**
     * Returns the number of currently registered servers.
     */
    public fun serverCount(): Int

    /**
     * Creates and registers a new server instance using the given [template].
     * If [name] is non-null, that name is used for the cloud id of the server, otherwise the name is based on the template id.
     */
    public fun createServer(template: ControllerServerTemplate, name: String? = null): Result<ControllerServer>
}
