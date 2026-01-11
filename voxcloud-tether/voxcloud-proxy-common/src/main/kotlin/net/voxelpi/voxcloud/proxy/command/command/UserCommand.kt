package net.voxelpi.voxcloud.proxy.command.command

import kotlinx.coroutines.async
import kotlinx.coroutines.future.await
import kotlinx.coroutines.runBlocking
import net.luckperms.api.LuckPermsProvider
import net.voxelpi.mclib.api.extension.toComponent
import net.voxelpi.mclib.api.profile.MinecraftIdentity
import net.voxelpi.voxcloud.proxy.ProxyTetherImpl
import net.voxelpi.voxcloud.proxy.command.ProxyCloudCommand
import net.voxelpi.voxcloud.proxy.command.ProxyCloudCommandSource
import net.voxelpi.voxcloud.tether.api.extensions.rankDisplayName
import org.incendo.cloud.CommandManager
import org.incendo.cloud.context.CommandContext
import org.incendo.cloud.kotlin.extension.buildAndRegister
import org.incendo.cloud.kotlin.extension.suggestionProvider
import org.incendo.cloud.parser.standard.StringParser.stringParser
import org.incendo.cloud.suggestion.SuggestionProvider
import java.util.UUID

class UserCommand(
    private val tether: ProxyTetherImpl,
) : ProxyCloudCommand {

    override fun register(manager: CommandManager<out ProxyCloudCommandSource<*, *>>) {
        manager.buildAndRegister("cloud") {
            permission = "voxcloud.command.user.info"

            literal("user")
            required("user", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { _, _ ->
                    tether.cloud.userService.userIdentities().map(MinecraftIdentity::username)
                }
            }

            handler(::handleUserInfo)
        }

        manager.buildAndRegister("cloud") {
            permission = "voxcloud.command.user.info"

            literal("user")
            required("user", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { _, _ ->
                    tether.cloud.userService.userIdentities().map(MinecraftIdentity::username)
                }
            }
            literal("info")

            handler(::handleUserInfo)
        }
    }

    private fun handleUserInfo(context: CommandContext<out ProxyCloudCommandSource<*, *>>) {
        val userIdentification: String = context["user"]

        val user = if (userIdentification.length <= 16) {
            // Parse identifier as username.
            val username = userIdentification
            runBlocking { tether.cloud.userService.user(username) }
        } else if (userIdentification.length == 36) {
            // Parse identifier as UUID.
            try {
                val uniqueId = UUID.fromString(userIdentification)
                runBlocking { tether.cloud.userService.user(uniqueId) }
            } catch (_: IllegalArgumentException) {
                tether.messageService.sendErrorUserNotFound(context.sender(), userIdentification)
                return
            }
        } else {
            tether.messageService.sendErrorUserNotFound(context.sender(), userIdentification)
            return
        }

        if (user == null) {
            tether.messageService.sendErrorUserNotFound(context.sender(), userIdentification)
            return
        }

        val (playTime, firstOnline, lastOnline) = runBlocking {
            val playTime = async { tether.cloud.userSessionService.formattedPlayTime(user) }
            val firstOnline = async { tether.cloud.userSessionService.formattedFirstOnline(user) }
            val lastOnline = async { tether.cloud.userSessionService.formattedLastOnline(user) }

            return@runBlocking Triple(playTime.await(), firstOnline.await(), lastOnline.await())
        }

        val luckUser = runBlocking {
            LuckPermsProvider.get().userManager.loadUser(user.uniqueId).await()
        }

        tether.messageService.sendUserInfo(
            context.sender(),
            user.name,
            user.uniqueId.toString(),
            user.isOnline().toComponent(),
            luckUser.rankDisplayName(),
            firstOnline,
            lastOnline,
            playTime
        )
    }
}
