package net.voxelpi.voxcloud.cloud.service.proxy

import net.voxelpi.voxcloud.cloud.VoxCloud
import net.voxelpi.voxcloud.cloud.service.CloudService
import net.voxelpi.voxcloud.network.api.service.NetworkServiceId
import net.voxelpi.voxcloud.network.api.service.proxy.NetworkProxy
import java.nio.file.Path
import java.util.UUID

class CloudProxy(
    cloud: VoxCloud,
    override val template: CloudProxyTemplate,
    directory: Path,
    port: Int,
) : CloudService(cloud, template, directory, port), NetworkProxy {

    override val serviceId: NetworkServiceId = NetworkServiceId.Simple(UUID.randomUUID(), NetworkProxy.SERVICE_NAME)

    override fun applicationPath(): Path {
        return directory.resolve("velocity.jar") // TODO: Hardcoded for now.
    }
}
