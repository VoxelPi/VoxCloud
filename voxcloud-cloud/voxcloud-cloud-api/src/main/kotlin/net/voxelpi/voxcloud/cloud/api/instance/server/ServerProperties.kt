package net.voxelpi.voxcloud.cloud.api.instance.server

import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.storage.property.BooleanPropertyDataType
import net.voxelpi.voxcloud.cloud.api.storage.property.ObjectPropertyDataType
import net.voxelpi.voxcloud.cloud.api.storage.property.Property
import kotlin.reflect.typeOf

public object ServerProperties {

    public val OPEN: Property<Boolean> = Property.ephemeral("voxcloud", "server/open", BooleanPropertyDataType)

    public val PLATFORM: Property<InstancePlatform.Server> = Property.ephemeral("voxcloud", "instance/platform", ObjectPropertyDataType(typeOf<InstancePlatform.Server>()))
}
