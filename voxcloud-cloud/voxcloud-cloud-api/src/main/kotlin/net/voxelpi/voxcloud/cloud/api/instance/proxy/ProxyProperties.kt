package net.voxelpi.voxcloud.cloud.api.instance.proxy

import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.storage.property.ObjectPropertyDataType
import net.voxelpi.voxcloud.cloud.api.storage.property.Property
import kotlin.reflect.typeOf

public object ProxyProperties {

    public val PLATFORM: Property<InstancePlatform.Proxy> = Property.ephemeral("voxcloud", "instance/platform", ObjectPropertyDataType(typeOf<InstancePlatform.Proxy>()))
}
