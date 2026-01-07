package net.voxelpi.voxcloud.cloud.instance

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstanceService
import net.voxelpi.voxcloud.cloud.instance.proxy.AbstractCloudProxyImpl
import net.voxelpi.voxcloud.cloud.instance.server.AbstractCloudServerImpl
import java.util.UUID

interface AbstractCloudInstanceServiceImpl : CloudInstanceService {

    override fun instance(id: CloudId): AbstractCloudInstanceImpl?

    override fun instance(uniqueId: UUID): AbstractCloudInstanceImpl?

    override fun instance(name: String): AbstractCloudInstanceImpl?

    override fun instance(base: String, index: Int): AbstractCloudInstanceImpl?

    override fun proxy(): AbstractCloudProxyImpl?

    override fun server(id: CloudId): AbstractCloudServerImpl?

    override fun server(uniqueId: UUID): AbstractCloudServerImpl?

    override fun server(name: String): AbstractCloudServerImpl?

    override fun server(base: String, index: Int): AbstractCloudServerImpl?

    override fun servers(): Map<CloudId, AbstractCloudServerImpl>
}
