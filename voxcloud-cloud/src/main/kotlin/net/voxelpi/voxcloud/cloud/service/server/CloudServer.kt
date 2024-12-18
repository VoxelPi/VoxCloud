package net.voxelpi.voxcloud.cloud.service.server

import net.voxelpi.voxcloud.cloud.VoxCloud
import net.voxelpi.voxcloud.cloud.service.CloudService
import net.voxelpi.voxcloud.network.api.service.NetworkServiceId
import net.voxelpi.voxcloud.network.api.service.server.NetworkServer
import java.nio.file.Path
import java.util.UUID

class CloudServer(
    cloud: VoxCloud,
    override val template: CloudServerTemplate,
    index: Int,
    directory: Path,
) : CloudService(cloud, template, directory), NetworkServer {

    override val name: String
        get() = serviceId.name

    override val port: Int
        get() = TODO("Not yet implemented")

    override val serviceId: NetworkServiceId = NetworkServiceId.Indexed(UUID.randomUUID(), template.id, index)

    override fun applicationPath(): Path {
        return directory.resolve("paper.jar") // TODO: Hardcoded for now.
    }
}
