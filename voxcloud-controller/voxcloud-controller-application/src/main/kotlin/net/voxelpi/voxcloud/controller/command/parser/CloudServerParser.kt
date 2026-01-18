package net.voxelpi.voxcloud.controller.command.parser

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.server.AsyncCloudServer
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

class CloudServerParser<C : Any> : ArgumentParser<C, AsyncCloudServer>, BlockingSuggestionProvider<C> {

    override fun parse(commandContext: CommandContext<C>, commandInput: CommandInput): ArgumentParseResult<AsyncCloudServer> {
        val cloud = commandContext[CloudCommandManager.CLOUD_KEY]

        val input = commandInput.readString()
        val server = cloud.instanceService.server(input)
            ?: return ArgumentParseResult.failure(CloudServerParseException(input, commandContext))

        return ArgumentParseResult.success(server)
    }

    override fun suggestions(context: CommandContext<C?>, input: CommandInput): Iterable<Suggestion> {
        val cloud = context[CloudCommandManager.CLOUD_KEY]
        return cloud.instanceService.serverIds().map(CloudId::name).map(Suggestion::suggestion)
    }

    class CloudServerParseException(
        val input: String,
        context: CommandContext<*>,
    ) : ParserException(
            CloudEntityCategoryParser::class.java,
            context,
            CloudCommandManager.ARGUMENT_PARES_FAILURE_CLOUD_SERVER,
            CaptionVariable.of("input", input),
        )
}

fun <C : Any> cloudServerParser(): ParserDescriptor<C, AsyncCloudServer> {
    return ParserDescriptor.of(CloudServerParser(), AsyncCloudServer::class.java)
}
