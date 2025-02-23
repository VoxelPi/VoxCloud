package net.voxelpi.voxcloud.proxy.velocity.command

import com.velocitypowered.api.command.CommandSource
import net.voxelpi.voxcloud.proxy.command.ProxyCloudCommandSource
import net.voxelpi.voxcloud.proxy.velocity.player.VelocityCloudPlayerImpl

typealias VelocityProxyCloudCommandSource = ProxyCloudCommandSource<CommandSource, VelocityCloudPlayerImpl>

typealias PlayerVelocityProxyCloudCommandSource = ProxyCloudCommandSource.Player<CommandSource, VelocityCloudPlayerImpl>

typealias SystemVelocityProxyCloudCommandSource = ProxyCloudCommandSource.System<CommandSource, VelocityCloudPlayerImpl>
