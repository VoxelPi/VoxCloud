package net.voxelpi.voxcloud.proxy.velocity.command.command

import io.leangen.geantyref.TypeToken
import net.kyori.adventure.key.Key
import net.kyori.adventure.sound.Sound
import net.voxelpi.voxcloud.proxy.velocity.VelocityProxyTetherImpl
import net.voxelpi.voxcloud.proxy.velocity.command.PlayerVelocityProxyCloudCommandSource
import net.voxelpi.voxcloud.proxy.velocity.command.VelocityProxyCloudCommand
import net.voxelpi.voxcloud.proxy.velocity.command.VelocityProxyCloudCommandSource
import org.incendo.cloud.CommandManager
import org.incendo.cloud.kotlin.extension.buildAndRegister
import kotlin.jvm.optionals.getOrNull

class WhereAmI2Command(
    private val tether: VelocityProxyTetherImpl,
) : VelocityProxyCloudCommand {

    override fun register(manager: CommandManager<VelocityProxyCloudCommandSource>) {
        manager.buildAndRegister("whereami2") {
            permission = "voxcloud.command.whereami"
            senderType = object : TypeToken<PlayerVelocityProxyCloudCommandSource>() {}

            flag("full", aliases = arrayOf("f"))

            handler { context ->
                val player = context.sender() as PlayerVelocityProxyCloudCommandSource
                val fullInfo = context.flags().isPresent("full")

                val proxyId = tether.id
                val serverId = player.player.platformPlayer.currentServer.getOrNull()?.let { tether.proxy.serverAdapterService.adapter(it.server).server.id }

                if (fullInfo) {
                    player.player.platformPlayer.sendRichMessage("You are on server: ${serverId?.qualifier} proxy: ${proxyId.qualifier}")
                } else {
                    player.player.platformPlayer.sendRichMessage("You are on server: ${serverId?.qualifier}")
                }

                player.playSound(Sound.sound(Key.key("minecraft", "block.note_block.pling"), Sound.Source.MASTER, 1f, 1f))
            }
        }
    }
}
