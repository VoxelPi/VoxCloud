package net.voxelpi.voxcloud.cloud.service

import net.voxelpi.voxcloud.cloud.VoxCloud
import net.voxelpi.voxcloud.cloud.service.proxy.CloudProxy
import net.voxelpi.voxcloud.cloud.service.proxy.CloudProxyConfig
import net.voxelpi.voxcloud.cloud.service.proxy.CloudProxyPlatform
import net.voxelpi.voxcloud.cloud.service.server.CloudServer
import net.voxelpi.voxcloud.network.api.service.NetworkServiceId
import net.voxelpi.voxcloud.network.api.service.NetworkServiceService
import net.voxelpi.voxcloud.network.api.service.proxy.NetworkProxy
import net.voxelpi.voxcloud.network.api.service.server.NetworkServer
import kotlin.concurrent.thread

class CloudServiceService(
    private val cloud: VoxCloud,
    private val templateService: CloudServiceTemplateService,
) : NetworkServiceService {

    private lateinit var proxy: CloudProxy

    private val servers: Map<NetworkServiceId, CloudServer> = mutableMapOf()

    fun init() {
        proxy = createProxy()
        proxy.prepare()
        thread(start = true) {
            proxy.start()
        }
    }

    override fun proxy(): CloudProxy {
        return proxy
    }

    override fun servers(): Collection<NetworkServer> {
        return servers.values
    }

    override fun server(templateId: String, index: Int): NetworkServer? {
        return servers.values.find { it.serviceId.name == "$templateId#$index" }
    }

    fun services(): Collection<CloudService> {
        val services = mutableListOf<CloudService>()
        services.addAll(servers.values)
        services.add(proxy)
        return services
    }

    fun serviceWithName(serviceName: String): CloudService? {
        return services().find { it.serviceId.name == serviceName }
    }

    private fun createProxy(): CloudProxy {
        val config = CloudProxyConfig(
            CloudProxyPlatform.Velocity,
            cloud.config.port,
        )

        return CloudProxy(
            cloud,
            config,
            templateService.proxyTemplate(),
            cloud.workspaceService.tempServicesDirectory.resolve(NetworkProxy.SERVICE_NAME),
        )
    }
}
