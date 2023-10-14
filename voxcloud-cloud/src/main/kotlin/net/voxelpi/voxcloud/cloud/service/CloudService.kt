package net.voxelpi.voxcloud.cloud.service

import net.voxelpi.voxcloud.api.service.NetworkService
import java.nio.file.Path

abstract class CloudService : NetworkService {

    val directory: Path
        get() = TODO("Not yet implemented")

    val process: CloudServiceProcess
        get() = TODO("Not yet implemented")

    fun prepare() {

    }
}
