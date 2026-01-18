package net.voxelpi.voxcloud.cloud.api.instance.server.state

import net.voxelpi.voxcloud.cloud.api.entity.property.state.PropertyMapState
import net.voxelpi.voxcloud.cloud.api.entity.state.MutableCloudEntityState
import net.voxelpi.voxcloud.cloud.api.entity.tag.state.TagSetState
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.server.ServerProperties

public data class MutableCloudServerState(
    override val entity: MutableCloudEntityState,
) : CloudServerState {

    override val properties: PropertyMapState
        get() = entity.properties

    override val tags: TagSetState
        get() = entity.tags

    override val platform: InstancePlatform.Server
        get() = properties[ServerProperties.PLATFORM] ?: throw IllegalArgumentException("Server platform property is not set for server state $id")

    override fun serverState(): CloudServerState {
        return mutableCopy()
    }

    override fun mutableCopy(): MutableCloudServerState {
        return MutableCloudServerState(entity.mutableCopy())
    }
}
