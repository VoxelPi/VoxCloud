package net.voxelpi.voxcloud.controller.command.parser

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.controller.command.CloudCommandManager
import net.voxelpi.voxcloud.controller.instance.server.ControllerServerImpl
import org.incendo.cloud.caption.CaptionVariable
import org.incendo.cloud.context.CommandContext
import org.incendo.cloud.context.CommandInput
import org.incendo.cloud.exception.parsing.ParserException
import org.incendo.cloud.parser.ArgumentParseResult
import org.incendo.cloud.parser.ArgumentParser
import org.incendo.cloud.parser.ParserDescriptor
import org.incendo.cloud.suggestion.BlockingSuggestionProvider
import org.incendo.cloud.suggestion.Suggestion

class ControllerServerParser<C : Any> : ArgumentParser<C, ControllerServerImpl>, BlockingSuggestionProvider<C> {

    override fun parse(commandContext: CommandContext<C>, commandInput: CommandInput): ArgumentParseResult<ControllerServerImpl> {
        val instanceService = commandContext[CloudCommandManager.INSTANCE_SERVICE_KEY]

        val input = commandInput.readString()
        val server = instanceService.server(input)
            ?: return ArgumentParseResult.failure(ControllerServerParseException(input, commandContext))

        return ArgumentParseResult.success(server)
    }

    override fun suggestions(context: CommandContext<C?>, input: CommandInput): Iterable<Suggestion> {
        val instanceService = context[CloudCommandManager.INSTANCE_SERVICE_KEY]
        return instanceService.serverIds().map(CloudId::name).map(Suggestion::suggestion)
    }

    class ControllerServerParseException(
        val input: String,
        context: CommandContext<*>,
    ) : ParserException(
            CloudEntityCategoryParser::class.java,
            context,
            CloudCommandManager.ARGUMENT_PARES_FAILURE_CONTROLLER_SERVER,
            CaptionVariable.of("input", input),
        )
}

fun <C : Any> serverParser(): ParserDescriptor<C, ControllerServerImpl> {
    return ParserDescriptor.of(ControllerServerParser(), ControllerServerImpl::class.java)
}
