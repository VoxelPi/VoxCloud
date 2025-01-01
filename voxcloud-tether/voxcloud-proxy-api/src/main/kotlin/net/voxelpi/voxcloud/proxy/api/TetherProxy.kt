package net.voxelpi.voxcloud.proxy.api

import net.voxelpi.voxcloud.cloud.api.instance.proxy.CloudProxy
import net.voxelpi.voxcloud.tether.api.TetherInstance

interface TetherProxy : TetherInstance, CloudProxy
