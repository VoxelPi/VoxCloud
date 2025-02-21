package net.voxelpi.voxcloud.cloud.api.instance.server

import net.voxelpi.voxcloud.cloud.api.storage.property.BooleanPropertyDataType
import net.voxelpi.voxcloud.cloud.api.storage.property.Property

public object ServerProperties {

    public val OPEN: Property<Boolean> = Property.ephemeral("voxcloud", "server/open", BooleanPropertyDataType)
}
