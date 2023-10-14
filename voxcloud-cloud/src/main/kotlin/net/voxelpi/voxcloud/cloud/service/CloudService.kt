package net.voxelpi.voxcloud.cloud.service

import net.voxelpi.voxcloud.api.service.NetworkService
import java.nio.file.Path

interface CloudService : NetworkService {
    val directory: Path

    val process: CloudServiceProcess
}
