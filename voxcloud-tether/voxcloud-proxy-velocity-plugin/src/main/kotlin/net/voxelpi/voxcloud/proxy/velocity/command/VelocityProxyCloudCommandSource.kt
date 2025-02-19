package net.voxelpi.voxcloud.proxy.velocity.command

import com.velocitypowered.api.command.CommandSource
import net.voxelpi.voxcloud.proxy.command.ProxyCloudCommandSource
import net.voxelpi.voxcloud.proxy.velocity.player.VelocityTetherPlayerImpl

typealias VelocityProxyCloudCommandSource = ProxyCloudCommandSource<CommandSource, VelocityTetherPlayerImpl>

typealias PlayerVelocityProxyCloudCommandSource = ProxyCloudCommandSource.Player<CommandSource, VelocityTetherPlayerImpl>

typealias SystemVelocityProxyCloudCommandSource = ProxyCloudCommandSource.System<CommandSource, VelocityTetherPlayerImpl>
