package net.voxelpi.voxcloud.cloud.instance.proxy

import net.voxelpi.voxcloud.cloud.api.entity.property.data.ObjectPropertyDataType
import net.voxelpi.voxcloud.cloud.api.entity.property.data.Property
import net.voxelpi.voxcloud.cloud.api.util.ResourcePackService
import net.voxelpi.voxcloud.cloud.config.ProxyConfig
import kotlin.reflect.typeOf

object InternalProxyProperties {

    val JOIN_QUEUES: Property<ProxyConfig.JoinQueues> = Property.persistent(
        "voxcloud",
        "join_queues",
        ObjectPropertyDataType(typeOf<ProxyConfig.JoinQueues>()),
    )

    val PING_RESPONSE: Property<ProxyConfig.PingResponse> = Property.persistent(
        "voxcloud",
        "ping_response",
        ObjectPropertyDataType(typeOf<ProxyConfig.PingResponse>()),
    )

    val TAB_LIST: Property<ProxyConfig.TabList> = Property.persistent(
        "voxcloud",
        "tab_list",
        ObjectPropertyDataType(typeOf<ProxyConfig.TabList>()),
    )

    val RESOURCE_PACK: Property<ResourcePackService.ResourcePackSource> = Property.persistent(
        "voxcloud",
        "resource_pack",
        ObjectPropertyDataType(typeOf<ResourcePackService.ResourcePackSource>()),
    )
}
