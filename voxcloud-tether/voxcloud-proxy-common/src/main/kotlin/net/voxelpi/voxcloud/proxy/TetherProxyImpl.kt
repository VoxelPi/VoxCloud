package net.voxelpi.voxcloud.proxy

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.proxy.api.TetherProxy
import net.voxelpi.voxcloud.tether.TetherInstanceImpl

class TetherProxyImpl(
    serviceId: CloudId,
) : TetherInstanceImpl(serviceId), TetherProxy
