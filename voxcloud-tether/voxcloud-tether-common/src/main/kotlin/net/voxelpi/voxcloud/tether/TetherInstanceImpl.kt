package net.voxelpi.voxcloud.tether

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.instance.CloudInstanceImpl
import net.voxelpi.voxcloud.tether.api.TetherInstance

abstract class TetherInstanceImpl(
    override val id: CloudId,
) : CloudInstanceImpl, TetherInstance
