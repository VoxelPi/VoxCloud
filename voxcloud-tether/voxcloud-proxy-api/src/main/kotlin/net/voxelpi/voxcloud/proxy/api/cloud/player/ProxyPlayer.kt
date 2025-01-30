package net.voxelpi.voxcloud.proxy.api.cloud.player

import net.voxelpi.voxcloud.cloud.api.instance.server.CloudServer
import net.voxelpi.voxcloud.cloud.api.player.CloudPlayer
import net.voxelpi.voxcloud.proxy.api.TetherProxy

public interface ProxyPlayer : CloudPlayer {

    override val proxy: TetherProxy

    override val server: CloudServer?
}
