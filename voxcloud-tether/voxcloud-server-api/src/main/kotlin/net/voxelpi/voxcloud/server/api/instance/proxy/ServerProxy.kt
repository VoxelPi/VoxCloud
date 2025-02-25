package net.voxelpi.voxcloud.server.api.instance.proxy

import net.voxelpi.voxcloud.cloud.api.instance.proxy.AsyncCloudProxy
import net.voxelpi.voxcloud.server.api.instance.ServerInstance

public interface ServerProxy : AsyncCloudProxy, ServerInstance
