package net.voxelpi.voxcloud.proxy.velocity.api.server

import com.velocitypowered.api.proxy.server.RegisteredServer
import net.voxelpi.voxcloud.proxy.api.server.ProxyServerAdapter
import net.voxelpi.voxcloud.proxy.velocity.api.player.VelocityTetherPlayer

public interface VelocityServerAdapter : ProxyServerAdapter<RegisteredServer, VelocityTetherPlayer>
