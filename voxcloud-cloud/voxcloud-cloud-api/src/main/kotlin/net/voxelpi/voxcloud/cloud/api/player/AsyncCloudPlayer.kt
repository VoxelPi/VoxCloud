package net.voxelpi.voxcloud.cloud.api.player

import net.voxelpi.voxcloud.cloud.api.storage.property.MutableAsyncPropertyMap

public interface AsyncCloudPlayer {

    public val properties: MutableAsyncPropertyMap
}
