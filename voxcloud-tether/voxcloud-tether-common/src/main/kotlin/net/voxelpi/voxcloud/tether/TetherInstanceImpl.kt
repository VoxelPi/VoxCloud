package net.voxelpi.voxcloud.tether

import net.voxelpi.voxcloud.cloud.api.NetworkId
import net.voxelpi.voxcloud.tether.api.TetherInstance

abstract class TetherInstanceImpl : TetherInstance {

    override val serviceId: NetworkId = NetworkId.fromQualifier(System.getenv("voxcloud_service_qualifier"))
}
