package net.voxelpi.voxcloud.controller.command.parser

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.AsyncCloudEntity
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

class CloudEntityParser<C : Any> : ArgumentParser<C, AsyncCloudEntity>, BlockingSuggestionProvider<C> {

    override fun parse(commandContext: CommandContext<C>, commandInput: CommandInput): ArgumentParseResult<AsyncCloudEntity> {
        val entityService = commandContext[CloudCommandManager.ENTITY_SERVICE_KEY]
        val category: CloudEntityCategory = commandContext["category"]

        val input = commandInput.readString()
        val entity = entityService.entity(category, input)
            ?: return ArgumentParseResult.failure(CloudEntityParseException(category, input, commandContext))

        return ArgumentParseResult.success(entity)
    }

    override fun suggestions(context: CommandContext<C?>, input: CommandInput): Iterable<Suggestion> {
        val entityService = context[CloudCommandManager.ENTITY_SERVICE_KEY]
        val category: CloudEntityCategory = context["category"]
        return entityService.entityIds(category).map(CloudId::name).map(Suggestion::suggestion)
    }

    class CloudEntityParseException(
        val category: CloudEntityCategory,
        val input: String,
        context: CommandContext<*>,
    ) : ParserException(
            CloudEntityParser::class.java,
            context,
            CloudCommandManager.ARGUMENT_PARES_FAILURE_CLOUD_ENTITY,
            CaptionVariable.of("input", input),
            CaptionVariable.of("category", category.id),
        )
}

fun <C : Any> cloudEntityParser(): ParserDescriptor<C, AsyncCloudEntity> {
    return ParserDescriptor.of(CloudEntityParser(), AsyncCloudEntity::class.java)
}
