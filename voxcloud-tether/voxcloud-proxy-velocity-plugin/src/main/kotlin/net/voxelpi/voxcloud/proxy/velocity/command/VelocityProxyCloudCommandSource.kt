package net.voxelpi.voxcloud.proxy.velocity.command

import com.velocitypowered.api.command.CommandSource
import net.voxelpi.voxcloud.proxy.command.ProxyCloudCommandSource
import net.voxelpi.voxcloud.proxy.velocity.player.VelocityProxyPlayerImpl

typealias VelocityProxyCloudCommandSource = ProxyCloudCommandSource<CommandSource, VelocityProxyPlayerImpl>

typealias PlayerVelocityProxyCloudCommandSource = ProxyCloudCommandSource.Player<CommandSource, VelocityProxyPlayerImpl>

typealias SystemVelocityProxyCloudCommandSource = ProxyCloudCommandSource.System<CommandSource, VelocityProxyPlayerImpl>
