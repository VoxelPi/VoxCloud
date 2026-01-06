package net.voxelpi.voxcloud.proxy.command

import net.kyori.adventure.text.Component
import net.voxelpi.voxcloud.proxy.ProxyTetherImpl
import net.voxelpi.voxcloud.proxy.command.command.HubCommand
import net.voxelpi.voxcloud.proxy.command.command.JoinCommand
import net.voxelpi.voxcloud.proxy.command.command.PingCommand
import net.voxelpi.voxcloud.proxy.command.command.PlayerCommand
import net.voxelpi.voxcloud.proxy.command.command.UserCommand
import net.voxelpi.voxcloud.proxy.command.command.WhereAmICommand
import net.voxelpi.voxcloud.proxy.command.parser.ProxyCloudPlayerParser
import org.incendo.cloud.CommandManager
import org.incendo.cloud.caption.Caption
import org.incendo.cloud.caption.CaptionProvider
import org.incendo.cloud.exception.ArgumentParseException
import org.incendo.cloud.execution.preprocessor.CommandPreprocessingContext
import org.incendo.cloud.execution.preprocessor.CommandPreprocessor
import org.incendo.cloud.key.CloudKey
import org.incendo.cloud.kotlin.extension.cloudKey
import org.incendo.cloud.kotlin.extension.registerHandler

abstract class ProxyCloudCommandService<C : ProxyCloudCommandSource<*, *>> {

    abstract val commandManager: CommandManager<C>

    protected fun registerCommonCommands(tether: ProxyTetherImpl) {
        HubCommand(tether).register(commandManager)
        JoinCommand.register(commandManager)
        PingCommand(tether).register(commandManager)
        PlayerCommand(tether).register(commandManager)
        UserCommand(tether).register(commandManager)
        WhereAmICommand(tether).register(commandManager)
    }

    protected fun registerExceptionHandler(tether: ProxyTetherImpl) {
        commandManager.exceptionController().apply {
            registerHandler<C, ArgumentParseException> { context ->
                val sender = context.context().sender()

                when (val cause = context.exception().cause) {
                    is ProxyCloudPlayerParser.PlayerParseException -> {
                        tether.messageService.sendErrorPlayerNotFound(sender, cause.input)
                    }
                    else -> {
                        sender.sendMessage(Component.text(context.exception().localizedMessage))
                    }
                }
            }
        }
    }

    protected fun registerCommonCommandPreprocessors(tether: ProxyTetherImpl) {
        commandManager.registerCommandPreProcessor(ProxyTetherCommandPreprocessor(tether))
    }

    protected fun registerCommonCaptions(tether: ProxyTetherImpl) {
        commandManager.captionRegistry().registerProvider(
            CaptionProvider.constantProvider<C>()
                .putCaption(ARGUMENT_PARES_FAILURE_CLOUD_PROXY_PLAYER, "'<input>' is not a valid player")
                .build()
        )
    }

    companion object {
        val PROXY_TETHER_KEY: CloudKey<ProxyTetherImpl> = cloudKey("tether")

        val ARGUMENT_PARES_FAILURE_CLOUD_PROXY_PLAYER = Caption.of("argument.parse.failure.cloud_proxy_player")
    }

    private class ProxyTetherCommandPreprocessor<C>(val tether: ProxyTetherImpl) : CommandPreprocessor<C> {

        override fun accept(context: CommandPreprocessingContext<C?>) {
            context.commandContext().store(PROXY_TETHER_KEY, tether)
        }
    }
}
