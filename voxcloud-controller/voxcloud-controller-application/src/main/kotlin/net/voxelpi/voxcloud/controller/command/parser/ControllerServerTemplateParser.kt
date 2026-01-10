package net.voxelpi.voxcloud.controller.command.parser

import net.voxelpi.voxcloud.controller.api.instance.server.ControllerServerTemplate
import net.voxelpi.voxcloud.controller.command.CloudCommandManager
import org.incendo.cloud.caption.CaptionVariable
import org.incendo.cloud.context.CommandContext
import org.incendo.cloud.context.CommandInput
import org.incendo.cloud.exception.parsing.ParserException
import org.incendo.cloud.parser.ArgumentParseResult
import org.incendo.cloud.parser.ArgumentParser
import org.incendo.cloud.parser.ParserDescriptor
import org.incendo.cloud.suggestion.BlockingSuggestionProvider
import org.incendo.cloud.suggestion.Suggestion

class ControllerServerTemplateParser<C : Any> : ArgumentParser<C, ControllerServerTemplate>, BlockingSuggestionProvider<C> {

    override fun parse(commandContext: CommandContext<C>, commandInput: CommandInput): ArgumentParseResult<ControllerServerTemplate> {
        val templateService = commandContext[CloudCommandManager.INSTANCE_TEMPLATE_SERVICE_KEY]

        val input = commandInput.readString()
        val template = templateService.serverTemplate(input)
            ?: return ArgumentParseResult.failure(ControllerServerTemplateParseException(input, commandContext))

        return ArgumentParseResult.success(template)
    }

    override fun suggestions(context: CommandContext<C?>, input: CommandInput): Iterable<Suggestion> {
        val templateService = context[CloudCommandManager.INSTANCE_TEMPLATE_SERVICE_KEY]
        return templateService.serverTemplates().map(ControllerServerTemplate::id).map(Suggestion::suggestion)
    }

    class ControllerServerTemplateParseException(
        val input: String,
        context: CommandContext<*>,
    ) : ParserException(
            CloudEntityCategoryParser::class.java,
            context,
            CloudCommandManager.ARGUMENT_PARES_FAILURE_CONTROLLER_SERVER_TEMPLATE,
            CaptionVariable.of("input", input),
        )
}

fun <C : Any> serverTemplateParser(): ParserDescriptor<C, ControllerServerTemplate> {
    return ParserDescriptor.of(ControllerServerTemplateParser(), ControllerServerTemplate::class.java)
}
