package net.voxelpi.voxcloud.cloud.api.instance

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.storage.property.EnumPropertyDataType
import net.voxelpi.voxcloud.cloud.api.storage.property.ObjectPropertyDataType
import net.voxelpi.voxcloud.cloud.api.storage.property.Property
import kotlin.reflect.typeOf

public object InstanceProperties {

    public val LIFECYCLE_STATE: Property<InstanceLifecycleState> = Property(Key.key("voxcloud", "instance/lifecycle_state"), EnumPropertyDataType(InstanceLifecycleState::class))

    public val PLAYERS: Property<List<InstancePlayerInfo>> = Property(Key.key("voxcloud", "instance/players"), ObjectPropertyDataType(typeOf<List<InstancePlayerInfo>>()))
}
