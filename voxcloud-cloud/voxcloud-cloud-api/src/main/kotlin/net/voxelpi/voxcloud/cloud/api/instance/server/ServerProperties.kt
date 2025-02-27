package net.voxelpi.voxcloud.cloud.api.instance.server

import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlayerInfo
import net.voxelpi.voxcloud.cloud.api.storage.property.BooleanPropertyDataType
import net.voxelpi.voxcloud.cloud.api.storage.property.IntPropertyDataType
import net.voxelpi.voxcloud.cloud.api.storage.property.ObjectPropertyDataType
import net.voxelpi.voxcloud.cloud.api.storage.property.Property
import net.voxelpi.voxcloud.cloud.api.storage.property.StringPropertyDataType
import kotlin.reflect.typeOf

public object ServerProperties {
    @Deprecated("Replaced with tag")
    public val OPEN: Property<Boolean> = Property.ephemeral("voxcloud", "server/open", BooleanPropertyDataType)

    public val PLATFORM: Property<InstancePlatform.Server> = Property.ephemeral("voxcloud", "instance/platform", ObjectPropertyDataType(typeOf<InstancePlatform.Server>()))

    public val MAP: Property<String> = Property.ephemeral("voxcloud", "server/map", StringPropertyDataType)

    public val STATE: Property<String> = Property.ephemeral("voxcloud", "server/state", StringPropertyDataType)

    public val PLAYERS: Property<List<InstancePlayerInfo>> = Property.ephemeral("voxcloud", "server/players", ObjectPropertyDataType(typeOf<List<InstancePlayerInfo>>()))

    public val PLAYER_COUNT: Property<Int> = Property.ephemeral("voxcloud", "server/player_count", IntPropertyDataType)

    public val MAX_PLAYER_COUNT: Property<Int> = Property.ephemeral("voxcloud", "server/max_player_count", IntPropertyDataType)
}
