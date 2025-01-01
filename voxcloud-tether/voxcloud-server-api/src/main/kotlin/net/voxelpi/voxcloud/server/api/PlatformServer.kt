package net.voxelpi.voxcloud.server.api

import net.voxelpi.voxcloud.cloud.api.instance.server.CloudServer
import net.voxelpi.voxcloud.tether.api.SelfInstance

interface PlatformServer : SelfInstance, CloudServer
