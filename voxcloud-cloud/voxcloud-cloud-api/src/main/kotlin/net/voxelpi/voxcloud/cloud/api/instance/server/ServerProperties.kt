package net.voxelpi.voxcloud.cloud.api.instance.server

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.storage.property.BooleanPropertyDataType
import net.voxelpi.voxcloud.cloud.api.storage.property.Property

public object ServerProperties {

    public val OPEN: Property<Boolean> = Property(Key.key("voxcloud", "server/open"), BooleanPropertyDataType)
}
