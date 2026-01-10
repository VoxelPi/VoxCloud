package net.voxelpi.voxcloud.cloud.instance.proxy

import net.voxelpi.voxcloud.cloud.api.entity.AsyncCloudEntity

@JvmRecord
data class EntityCloudProxy(
    override val entity: AsyncCloudEntity,
) : AbstractAsyncCloudProxyImpl
