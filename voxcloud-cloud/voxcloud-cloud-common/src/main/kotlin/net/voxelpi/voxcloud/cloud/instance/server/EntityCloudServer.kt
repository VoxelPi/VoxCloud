package net.voxelpi.voxcloud.cloud.instance.server

import net.voxelpi.voxcloud.cloud.api.entity.AsyncCloudEntity

@JvmRecord
data class EntityCloudServer(
    override val entity: AsyncCloudEntity,
) : AbstractAsyncCloudServerImpl
