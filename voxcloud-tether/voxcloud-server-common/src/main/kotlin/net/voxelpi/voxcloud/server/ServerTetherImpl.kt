package net.voxelpi.voxcloud.server

import net.voxelpi.voxcloud.server.adventure.CloudPlayerAudienceHandler
import net.voxelpi.voxcloud.server.api.ServerTether
import net.voxelpi.voxcloud.tether.TetherImpl

abstract class ServerTetherImpl : TetherImpl(), ServerTether {

    abstract val cloudPlayerAudienceHandler: CloudPlayerAudienceHandler
}
