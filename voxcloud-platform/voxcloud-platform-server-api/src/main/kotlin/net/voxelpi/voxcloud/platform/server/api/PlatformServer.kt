package net.voxelpi.voxcloud.platform.server.api

import net.voxelpi.voxcloud.network.api.service.server.NetworkServer
import net.voxelpi.voxcloud.platform.api.PlatformService

interface PlatformServer : PlatformService, NetworkServer
