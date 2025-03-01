package net.voxelpi.voxcloud.controller.instance.proxy

import kotlinx.coroutines.runBlocking
import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.InstanceProperties
import net.voxelpi.voxcloud.cloud.api.instance.proxy.ProxyProperties
import net.voxelpi.voxcloud.cloud.api.storage.property.MonitoredPropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.tag.MonitoredTagSet
import net.voxelpi.voxcloud.cloud.instance.proxy.CloudProxyImpl
import net.voxelpi.voxcloud.cloud.instance.proxy.InternalProxyProperties
import net.voxelpi.voxcloud.controller.ControllerImpl
import net.voxelpi.voxcloud.controller.api.instance.proxy.ControllerProxy
import net.voxelpi.voxcloud.controller.api.instance.proxy.ControllerProxyConfig
import net.voxelpi.voxcloud.controller.instance.ControllerInstanceImpl
import java.nio.file.Path
import kotlin.io.path.ExperimentalPathApi
import kotlin.io.path.deleteRecursively

class ControllerProxyImpl(
    controller: ControllerImpl,
    override val config: ControllerProxyConfig,
    directory: Path,
    port: Int,
) : ControllerInstanceImpl(controller, config, directory, port), CloudProxyImpl, ControllerProxy {

    override val platform: InstancePlatform.Proxy
        get() = config.platform

    override val properties: MonitoredPropertyMap = runBlocking {
        val initialProperties = config.properties.mutableCopy()
        initialProperties[InstanceProperties.LIFECYCLE_STATE] = lifecycleState
        initialProperties[ProxyProperties.PLAYERS] = emptyList()
        initialProperties[ProxyProperties.PLAYER_COUNT] = 0
        initialProperties[ProxyProperties.MAX_PLAYER_COUNT] = 0
        initialProperties[InternalProxyProperties.PING_RESPONSE] = controller.config.pingResponse
        initialProperties[InternalProxyProperties.TAB_LIST] = controller.config.tabList
        initialProperties[InternalProxyProperties.RESOURCE_PACK] = controller.config.resourcePack
        MonitoredPropertyMap.create(controller.cloudCache, "proxy:${id.uniqueId}:properties", initialProperties)
    }

    override val tags: MonitoredTagSet = runBlocking {
        val initialTags = config.tags.mutableCopy()
        initialTags.add(Key.key("voxcloud", "proxy"))
        MonitoredTagSet.create(initialTags, controller.cloudCache, "proxy", id)
    }

    init {
        controller.cloudCache.connection.sync().set("proxy:${id.uniqueId}:id", id.qualifier)
    }

    override fun cleanup() {
        super.cleanup()
        runBlocking { tags.clear() }
        controller.cloudCache.connection.sync().del(
            "proxy:${id.uniqueId}:id",
            "proxy:${id.uniqueId}:properties",
            "proxy:${id.uniqueId}:tags",
        )
    }

    @OptIn(ExperimentalPathApi::class)
    fun delete() {
        runCatching { directory.deleteRecursively() }
        controller.instanceService.unregisterProxy(this)
        cleanup()
    }
}
