package net.voxelpi.voxcloud.cloud.api.instance.proxy

import net.voxelpi.voxcloud.cloud.api.entity.property.data.IntPropertyDataType
import net.voxelpi.voxcloud.cloud.api.entity.property.data.ObjectPropertyDataType
import net.voxelpi.voxcloud.cloud.api.entity.property.data.Property
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlayerInfo
import kotlin.reflect.typeOf

public object ProxyProperties {

    public val PLATFORM: Property<InstancePlatform.Proxy> = Property.ephemeral("voxcloud", "instance/platform", ObjectPropertyDataType(typeOf<InstancePlatform.Proxy>()))

    public val PLAYERS: Property<List<InstancePlayerInfo>> = Property.ephemeral("voxcloud", "proxy/players", ObjectPropertyDataType(typeOf<List<InstancePlayerInfo>>()))

    public val PLAYER_COUNT: Property<Int> = Property.ephemeral("voxcloud", "proxy/player_count", IntPropertyDataType)

    public val MAX_PLAYER_COUNT: Property<Int> = Property.ephemeral("voxcloud", "proxy/max_player_count", IntPropertyDataType)
}
