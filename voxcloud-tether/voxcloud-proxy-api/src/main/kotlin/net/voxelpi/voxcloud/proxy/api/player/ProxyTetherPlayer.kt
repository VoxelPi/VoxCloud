package net.voxelpi.voxcloud.proxy.api.player

import net.voxelpi.voxcloud.proxy.api.cloud.player.ProxyPlayer
import net.voxelpi.voxcloud.tether.api.player.TetherPlayer

public interface ProxyTetherPlayer<P : Any> : TetherPlayer, ProxyPlayer {

    public val platformPlayer: P
}
