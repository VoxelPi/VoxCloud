package net.voxelpi.voxcloud.cloud.api.instance

import net.voxelpi.voxcloud.cloud.api.storage.property.EnumPropertyDataType
import net.voxelpi.voxcloud.cloud.api.storage.property.ObjectPropertyDataType
import net.voxelpi.voxcloud.cloud.api.storage.property.Property
import kotlin.reflect.typeOf

public object InstanceProperties {

    public val PLATFORM: Property<InstancePlatform> = Property.ephemeral("voxcloud", "instance/platform", ObjectPropertyDataType(typeOf<InstancePlatform>()))

    public val LIFECYCLE_STATE: Property<InstanceLifecycleState> = Property.ephemeral("voxcloud", "instance/lifecycle_state", EnumPropertyDataType(InstanceLifecycleState::class))

    public val PLAYERS: Property<List<InstancePlayerInfo>> = Property.ephemeral("voxcloud", "instance/players", ObjectPropertyDataType(typeOf<List<InstancePlayerInfo>>()))
}
