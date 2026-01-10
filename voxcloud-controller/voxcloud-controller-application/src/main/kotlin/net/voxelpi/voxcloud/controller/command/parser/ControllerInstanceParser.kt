package net.voxelpi.voxcloud.controller.command.parser

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.controller.command.CloudCommandManager
import net.voxelpi.voxcloud.controller.instance.ControllerInstanceImpl
import org.incendo.cloud.caption.CaptionVariable
import org.incendo.cloud.context.CommandContext
import org.incendo.cloud.context.CommandInput
import org.incendo.cloud.exception.parsing.ParserException
import org.incendo.cloud.parser.ArgumentParseResult
import org.incendo.cloud.parser.ArgumentParser
import org.incendo.cloud.parser.ParserDescriptor
import org.incendo.cloud.suggestion.BlockingSuggestionProvider
import org.incendo.cloud.suggestion.Suggestion

class ControllerInstanceParser<C : Any> : ArgumentParser<C, ControllerInstanceImpl>, BlockingSuggestionProvider<C> {

    override fun parse(commandContext: CommandContext<C>, commandInput: CommandInput): ArgumentParseResult<ControllerInstanceImpl> {
        val instanceService = commandContext[CloudCommandManager.INSTANCE_SERVICE_KEY]

        val input = commandInput.readString()
        val instance = instanceService.instance(input)
            ?: return ArgumentParseResult.failure(ControllerInstanceParseException(input, commandContext))

        return ArgumentParseResult.success(instance)
    }

    override fun suggestions(context: CommandContext<C?>, input: CommandInput): Iterable<Suggestion> {
        val instanceService = context[CloudCommandManager.INSTANCE_SERVICE_KEY]
        return instanceService.instanceIds().map(CloudId::name).map(Suggestion::suggestion)
    }

    class ControllerInstanceParseException(
        val input: String,
        context: CommandContext<*>,
    ) : ParserException(
            CloudEntityCategoryParser::class.java,
            context,
            CloudCommandManager.ARGUMENT_PARES_FAILURE_CONTROLLER_INSTANCE,
            CaptionVariable.of("input", input),
        )
}

fun <C : Any> instanceParser(): ParserDescriptor<C, ControllerInstanceImpl> {
    return ParserDescriptor.of(ControllerInstanceParser(), ControllerInstanceImpl::class.java)
}
