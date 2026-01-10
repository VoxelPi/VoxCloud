package net.voxelpi.voxcloud.server.instance

import net.voxelpi.voxcloud.cloud.instance.AbstractAsyncCloudInstanceImpl
import net.voxelpi.voxcloud.server.api.instance.ServerInstance

interface ServerInstanceImpl : AbstractAsyncCloudInstanceImpl, ServerInstance
