package net.voxelpi.voxcloud.tether

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.instance.AbstractCloudInstanceImpl
import net.voxelpi.voxcloud.tether.api.TetherInstance

abstract class TetherInstanceImpl(
    override val id: CloudId,
) : AbstractCloudInstanceImpl, TetherInstance
