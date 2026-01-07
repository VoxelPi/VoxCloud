package net.voxelpi.voxcloud.controller.command.parser

import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategory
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

class CloudEntityCategoryParser<C : Any> : ArgumentParser<C, CloudEntityCategory>, BlockingSuggestionProvider<C> {

    override fun parse(commandContext: CommandContext<C>, commandInput: CommandInput): ArgumentParseResult<CloudEntityCategory> {
        val entityService = commandContext[CloudCommandManager.ENTITY_SERVICE_KEY]

        val input = commandInput.readString()
        val category = entityService.entityCategory(input)
            ?: return ArgumentParseResult.failure(CloudEntityCategoryParseException(input, commandContext))

        return ArgumentParseResult.success(category)
    }

    override fun suggestions(context: CommandContext<C?>, input: CommandInput): Iterable<Suggestion> {
        val entityService = context[CloudCommandManager.ENTITY_SERVICE_KEY]
        return entityService.entityCategories().map(CloudEntityCategory::id).map(Suggestion::suggestion)
    }

    class CloudEntityCategoryParseException(
        val input: String,
        context: CommandContext<*>,
    ) : ParserException(
            CloudEntityCategoryParser::class.java,
            context,
            CloudCommandManager.ARGUMENT_PARES_FAILURE_CLOUD_ENTITY_CATEGORY,
            CaptionVariable.of("input", input),
        )
}

fun <C : Any> cloudEntityCategoryParser(): ParserDescriptor<C, CloudEntityCategory> {
    return ParserDescriptor.of(CloudEntityCategoryParser(), CloudEntityCategory::class.java)
}
