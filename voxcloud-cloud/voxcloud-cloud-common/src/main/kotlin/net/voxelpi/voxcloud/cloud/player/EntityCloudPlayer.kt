package net.voxelpi.voxcloud.cloud.player

import net.voxelpi.voxcloud.cloud.api.entity.AsyncCloudEntity

class EntityCloudPlayer(
    override val entity: AsyncCloudEntity,
) : AbstractAsyncCloudPlayerImpl
