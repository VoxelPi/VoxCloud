package net.voxelpi.voxcloud.cloud.instance

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstanceService
import net.voxelpi.voxcloud.cloud.instance.proxy.CloudProxyImpl
import net.voxelpi.voxcloud.cloud.instance.server.CloudServerImpl
import java.util.UUID

interface CloudInstanceServiceImpl : CloudInstanceService {

    override fun instance(id: CloudId): CloudInstanceImpl?

    override fun instance(uniqueId: UUID): CloudInstanceImpl?

    override fun instance(name: String): CloudInstanceImpl?

    override fun instance(base: String, index: Int): CloudInstanceImpl?

    override fun instances(): Collection<CloudInstanceImpl>

    override fun proxy(): CloudProxyImpl?

    override fun server(id: CloudId): CloudServerImpl?

    override fun server(uniqueId: UUID): CloudServerImpl?

    override fun server(name: String): CloudServerImpl?

    override fun server(base: String, index: Int): CloudServerImpl?

    override fun servers(): Collection<CloudServerImpl>
}
