package net.voxelpi.voxcloud.cloud.api.instance.server

import net.voxelpi.voxcloud.cloud.api.entity.property.data.IntPropertyDataType
import net.voxelpi.voxcloud.cloud.api.entity.property.data.ObjectPropertyDataType
import net.voxelpi.voxcloud.cloud.api.entity.property.data.Property
import net.voxelpi.voxcloud.cloud.api.entity.property.data.StringPropertyDataType
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlayerInfo
import kotlin.reflect.typeOf

public object ServerProperties {

    public val PLATFORM: Property<InstancePlatform.Server> = Property.ephemeral("voxcloud", "instance/platform", ObjectPropertyDataType(typeOf<InstancePlatform.Server>()))

    public val MAP: Property<String> = Property.ephemeral("voxcloud", "server/map", StringPropertyDataType)

    public val STATE: Property<String> = Property.ephemeral("voxcloud", "server/state", StringPropertyDataType)

    public val PLAYERS: Property<List<InstancePlayerInfo>> = Property.ephemeral("voxcloud", "server/players", ObjectPropertyDataType(typeOf<List<InstancePlayerInfo>>()))

    public val PLAYER_COUNT: Property<Int> = Property.ephemeral("voxcloud", "server/player_count", IntPropertyDataType)

    public val MAX_PLAYER_COUNT: Property<Int> = Property.ephemeral("voxcloud", "server/max_player_count", IntPropertyDataType)

    public val PORT: Property<Int> = Property.ephemeral("voxcloud", "server/port", IntPropertyDataType)
}
