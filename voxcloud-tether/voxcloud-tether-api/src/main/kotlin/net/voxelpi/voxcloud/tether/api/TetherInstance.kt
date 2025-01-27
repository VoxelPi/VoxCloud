package net.voxelpi.voxcloud.tether.api

import net.voxelpi.voxcloud.cloud.api.instance.CloudInstance
import net.voxelpi.voxcloud.cloud.api.storage.property.MutablePropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.tag.MutableTagSet

public interface TetherInstance : CloudInstance {

    public val tags: MutableTagSet

    public val properties: MutablePropertyMap
}
