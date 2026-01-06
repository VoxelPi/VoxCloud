package net.voxelpi.voxcloud.controller.instance.proxy

import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategories
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntitySubscription
import net.voxelpi.voxcloud.cloud.api.instance.InstanceLifecycleState
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.InstanceProperties
import net.voxelpi.voxcloud.cloud.api.instance.proxy.ProxyProperties
import net.voxelpi.voxcloud.cloud.api.instance.proxy.ProxyTags
import net.voxelpi.voxcloud.cloud.instance.proxy.CloudProxyImpl
import net.voxelpi.voxcloud.cloud.instance.proxy.InternalProxyProperties
import net.voxelpi.voxcloud.controller.ControllerImpl
import net.voxelpi.voxcloud.controller.api.instance.proxy.ControllerProxy
import net.voxelpi.voxcloud.controller.api.instance.proxy.ControllerProxyConfig
import net.voxelpi.voxcloud.controller.instance.ControllerInstanceImpl
import java.nio.file.Path

class ControllerProxyImpl private constructor(
    controller: ControllerImpl,
    override val config: ControllerProxyConfig,
    entity: CloudEntitySubscription,
    directory: Path,
    port: Int,
) : ControllerInstanceImpl(controller, config, entity, directory, port), CloudProxyImpl, ControllerProxy {

    override val platform: InstancePlatform.Proxy
        get() = config.platform

    override suspend fun delete() {
        super.delete()
        controller.instanceService.unregisterProxy(this)
        cleanup()
    }

    companion object {

        suspend fun create(
            controller: ControllerImpl,
            config: ControllerProxyConfig,
            directory: Path,
            port: Int,
        ): Result<ControllerProxyImpl> = runCatching {
            // Create the initial property map state of the proxy.
            val initialProperties = config.properties.mutableCopy()
            initialProperties[InstanceProperties.LIFECYCLE_STATE] = InstanceLifecycleState.STOPPED
            initialProperties[ProxyProperties.PLAYERS] = emptyList()
            initialProperties[ProxyProperties.PLAYER_COUNT] = 0
            initialProperties[ProxyProperties.MAX_PLAYER_COUNT] = 0
            initialProperties[InternalProxyProperties.JOIN_QUEUES] = ControllerImpl.config.joinQueues
            initialProperties[InternalProxyProperties.PING_RESPONSE] = controller.config.pingResponse
            initialProperties[InternalProxyProperties.TAB_LIST] = controller.config.tabList
            initialProperties[InternalProxyProperties.RESOURCE_PACK] = controller.config.resourcePack

            // Create the initial tag set state of the proxy.
            val initialTags = config.tags.mutableCopy()
            initialTags.add(ProxyTags.PROXY)

            // Create the cloud entity of the proxy and subscribe to it.
            val entity = controller.entityService.createEntity(
                CloudEntityCategories.PROXY,
                config.id,
                initialProperties,
                initialTags,
            ).getOrThrow()

            // Create and return the proxy.
            ControllerProxyImpl(controller, config, entity, directory, port)
        }
    }
}
