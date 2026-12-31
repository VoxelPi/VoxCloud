package net.voxelpi.voxcloud.controller.instance.proxy

import net.voxelpi.event.EventScope
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategories
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityService
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntitySubscription
import net.voxelpi.voxcloud.cloud.api.instance.InstanceLifecycleState
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.InstanceProperties
import net.voxelpi.voxcloud.cloud.api.instance.proxy.ProxyProperties
import net.voxelpi.voxcloud.cloud.api.instance.proxy.ProxyTags
import net.voxelpi.voxcloud.cloud.instance.proxy.AbstractCloudProxyImpl
import net.voxelpi.voxcloud.cloud.instance.proxy.InternalProxyProperties
import net.voxelpi.voxcloud.controller.ControllerApplication
import net.voxelpi.voxcloud.controller.ControllerContextImpl
import net.voxelpi.voxcloud.controller.api.instance.InstanceDeploymentOptions
import net.voxelpi.voxcloud.controller.api.instance.proxy.ControllerProxy
import net.voxelpi.voxcloud.controller.api.instance.proxy.ControllerProxyConfig
import net.voxelpi.voxcloud.controller.instance.ControllerInstanceImpl
import java.nio.file.Path

class ControllerProxyImpl private constructor(
    controller: ControllerContextImpl,
    override val config: ControllerProxyConfig,
    eventScope: EventScope,
    entity: CloudEntitySubscription,
    directory: Path,
    deploymentOptions: InstanceDeploymentOptions,
    port: Int,
    proxyForwardingSecret: String,
) : ControllerInstanceImpl(controller, config, eventScope, entity, directory, deploymentOptions, port, proxyForwardingSecret), AbstractCloudProxyImpl, ControllerProxy {

    override val platform: InstancePlatform.Proxy
        get() = config.platform

    override fun unregister() {
        controller.instanceService.handleProxyDelete(this)
    }

    companion object {

        suspend fun create(
            controller: ControllerContextImpl,
            eventScope: EventScope,
            entityService: CloudEntityService,
            config: ControllerProxyConfig,
            directory: Path,
            deploymentOptions: InstanceDeploymentOptions,
            port: Int,
            proxyForwardingSecret: String,
        ): Result<ControllerProxyImpl> = runCatching {
            // Create the initial property map state of the proxy.
            val initialProperties = config.properties.mutableCopy()
            initialProperties[InstanceProperties.LIFECYCLE_STATE] = InstanceLifecycleState.STOPPED
            initialProperties[ProxyProperties.PLAYERS] = emptyList()
            initialProperties[ProxyProperties.PLAYER_COUNT] = 0
            initialProperties[ProxyProperties.MAX_PLAYER_COUNT] = 0
            initialProperties[InternalProxyProperties.JOIN_QUEUES] = ControllerApplication.config.joinQueues
            initialProperties[InternalProxyProperties.PING_RESPONSE] = controller.config.pingResponse
            initialProperties[InternalProxyProperties.TAB_LIST] = controller.config.tabList
            initialProperties[InternalProxyProperties.RESOURCE_PACK] = controller.config.resourcePack

            // Create the initial tag set state of the proxy.
            val initialTags = config.tags.mutableCopy()
            initialTags.add(ProxyTags.PROXY)

            // Create the cloud entity of the proxy and subscribe to it.
            val entity = entityService.createEntity(
                CloudEntityCategories.PROXY,
                config.id,
                initialProperties,
                initialTags,
            ).getOrThrow()

            // Create and return the proxy.
            ControllerProxyImpl(controller, config, eventScope, entity, directory, deploymentOptions, port, proxyForwardingSecret)
        }
    }
}
