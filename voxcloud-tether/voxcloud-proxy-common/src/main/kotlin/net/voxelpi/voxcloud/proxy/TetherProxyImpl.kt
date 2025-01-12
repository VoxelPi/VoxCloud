package net.voxelpi.voxcloud.proxy

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.proxy.api.TetherProxy
import net.voxelpi.voxcloud.tether.TetherInstanceImpl

class TetherProxyImpl(
    id: CloudId,
    override val platform: InstancePlatform.Proxy,
) : TetherInstanceImpl(id), TetherProxy {

    override val port: Int
        get() = TODO("Not yet implemented")
}
