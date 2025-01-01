package net.voxelpi.voxcloud.tether

import net.voxelpi.voxcloud.cloud.CloudNodeImpl
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.tether.api.Tether

abstract class TetherImpl : CloudNodeImpl(), Tether {

    override val id: CloudId = CloudId.fromQualifier(System.getenv("VOXCLOUD_INSTANCE_ID"))
}
