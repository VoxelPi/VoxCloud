package net.voxelpi.voxcloud.cloud.api.instance

import net.voxelpi.voxcloud.cloud.api.entity.property.data.EnumPropertyDataType
import net.voxelpi.voxcloud.cloud.api.entity.property.data.ObjectPropertyDataType
import net.voxelpi.voxcloud.cloud.api.entity.property.data.Property
import kotlin.reflect.typeOf

public object InstanceProperties {

    public val PLATFORM: Property<InstancePlatform> = Property.ephemeral("voxcloud", "instance/platform", ObjectPropertyDataType(typeOf<InstancePlatform>()))

    public val LIFECYCLE_STATE: Property<InstanceLifecycleState> = Property.ephemeral("voxcloud", "instance/lifecycle_state", EnumPropertyDataType(InstanceLifecycleState::class))
}
