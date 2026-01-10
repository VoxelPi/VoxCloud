package net.voxelpi.voxcloud.controller.command.parser

import net.voxelpi.mclib.api.profile.MinecraftIdentity
import net.voxelpi.voxcloud.controller.command.CloudCommandManager
import net.voxelpi.voxcloud.controller.player.ControllerCloudPlayerImpl
import org.incendo.cloud.caption.CaptionVariable
import org.incendo.cloud.context.CommandContext
import org.incendo.cloud.context.CommandInput
import org.incendo.cloud.exception.parsing.ParserException
import org.incendo.cloud.parser.ArgumentParseResult
import org.incendo.cloud.parser.ArgumentParser
import org.incendo.cloud.parser.ParserDescriptor
import org.incendo.cloud.suggestion.BlockingSuggestionProvider
import org.incendo.cloud.suggestion.Suggestion

class ControllerPlayerParser<C : Any> : ArgumentParser<C, ControllerCloudPlayerImpl>, BlockingSuggestionProvider<C> {

    override fun parse(commandContext: CommandContext<C>, commandInput: CommandInput): ArgumentParseResult<ControllerCloudPlayerImpl> {
        val playerService = commandContext[CloudCommandManager.PLAYER_SERVICE_KEY]

        val input = commandInput.readString()
        val player = playerService.player(input)
            ?: return ArgumentParseResult.failure(ControllerPlayerParseException(input, commandContext))

        return ArgumentParseResult.success(player)
    }

    override fun suggestions(context: CommandContext<C?>, input: CommandInput): Iterable<Suggestion> {
        val playerService = context[CloudCommandManager.PLAYER_SERVICE_KEY]
        return playerService.playerIdentities().map(MinecraftIdentity::username).map(Suggestion::suggestion)
    }

    class ControllerPlayerParseException(
        val input: String,
        context: CommandContext<*>,
    ) : ParserException(
            CloudEntityCategoryParser::class.java,
            context,
            CloudCommandManager.ARGUMENT_PARES_FAILURE_CONTROLLER_PLAYER,
            CaptionVariable.of("input", input),
        )
}

fun <C : Any> playerParser(): ParserDescriptor<C, ControllerCloudPlayerImpl> {
    return ParserDescriptor.of(ControllerPlayerParser(), ControllerCloudPlayerImpl::class.java)
}
