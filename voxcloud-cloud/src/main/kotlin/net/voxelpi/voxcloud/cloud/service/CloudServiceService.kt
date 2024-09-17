package net.voxelpi.voxcloud.cloud.service

import net.voxelpi.voxcloud.cloud.VoxCloud
import net.voxelpi.voxcloud.cloud.service.proxy.CloudProxy
import net.voxelpi.voxcloud.cloud.service.server.CloudServer
import net.voxelpi.voxcloud.network.api.service.NetworkServiceId
import net.voxelpi.voxcloud.network.api.service.NetworkServiceService
import net.voxelpi.voxcloud.network.api.service.server.NetworkServer

class CloudServiceService(
    private val cloud: VoxCloud,
    private val groupService: CloudServiceGroupService,
) : NetworkServiceService {

    private lateinit var proxy: CloudProxy

    private val servers: Map<NetworkServiceId, CloudServer> = mutableMapOf()

    fun init() {
        proxy = createProxy()
//        proxy.prepare()
//        thread(start = true) {
//            proxy.start()
//        }
    }

    override fun proxy(): CloudProxy {
        return proxy
    }

    override fun servers(): Collection<NetworkServer> {
        return servers.values
    }

    override fun server(groupId: String, index: Int): NetworkServer? {
        return servers.values.find { it.serviceId.taskName == groupId && it.serviceId.taskServiceId == index }
    }

    private fun createProxy(): CloudProxy {
        return CloudProxy(cloud, groupService.proxyGroup())
    }
}
