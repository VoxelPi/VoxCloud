package net.voxelpi.voxcloud.proxy.velocity.command.command

import com.velocitypowered.api.command.CommandSource
import com.velocitypowered.api.proxy.Player
import net.voxelpi.voxcloud.proxy.velocity.VelocityProxyTetherImpl
import net.voxelpi.voxcloud.proxy.velocity.command.VelocityVoxCloudBaseCommand
import org.incendo.cloud.CommandManager
import org.incendo.cloud.kotlin.extension.buildAndRegister
import kotlin.jvm.optionals.getOrNull

class WhereAmICommand(
    private val tether: VelocityProxyTetherImpl,
) : VelocityVoxCloudBaseCommand {

    override fun register(manager: CommandManager<CommandSource>) {
        manager.buildAndRegister("whereami") {
            permission = "voxcloud.command.whereami"
            senderType(Player::class)

            flag("full", aliases = arrayOf("f"))

            handler { context ->
                val player = context.sender() as Player
                val fullInfo = context.flags().isPresent("full")

                val proxyId = tether.id
                val serverId = player.currentServer.getOrNull()?.let { tether.serverAdapterService.adapter(it.server).server.id }

                if (fullInfo) {
                    player.sendRichMessage("You are on server: ${serverId?.qualifier} proxy: ${proxyId.qualifier}")
                } else {
                    player.sendRichMessage("You are on server: ${serverId?.qualifier}")
                }
            }
        }
    }
}
