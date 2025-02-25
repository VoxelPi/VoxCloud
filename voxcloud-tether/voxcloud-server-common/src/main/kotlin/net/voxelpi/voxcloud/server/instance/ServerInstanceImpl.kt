package net.voxelpi.voxcloud.server.instance

import net.voxelpi.voxcloud.cloud.instance.AsyncCloudInstanceImpl
import net.voxelpi.voxcloud.server.api.instance.ServerInstance

interface ServerInstanceImpl : AsyncCloudInstanceImpl, ServerInstance
