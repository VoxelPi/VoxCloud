package net.voxelpi.voxcloud.controller.command.parser

import net.voxelpi.voxcloud.controller.artifact.ArtifactImpl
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

class ArtifactParser<C : Any> : ArgumentParser<C, ArtifactImpl<*, *, *, *, *, *>>, BlockingSuggestionProvider<C> {

    override fun parse(commandContext: CommandContext<C>, commandInput: CommandInput): ArgumentParseResult<ArtifactImpl<*, *, *, *, *, *>> {
        val artifactService = commandContext[CloudCommandManager.ARTIFACT_SERVICE_KEY]

        val input = commandInput.readString()
        val artifact = artifactService.artifacts[input]
            ?: return ArgumentParseResult.failure(ControllerArtifactParseException(input, commandContext))

        return ArgumentParseResult.success(artifact)
    }

    override fun suggestions(context: CommandContext<C?>, input: CommandInput): Iterable<Suggestion> {
        val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
        return artifactService.artifacts.keys.map(Suggestion::suggestion)
    }

    class ControllerArtifactParseException(
        val input: String,
        context: CommandContext<*>,
    ) : ParserException(
            CloudEntityCategoryParser::class.java,
            context,
            CloudCommandManager.ARGUMENT_PARES_FAILURE_ARTIFACT,
            CaptionVariable.of("input", input),
        )
}

fun <C : Any> artifactParser(): ParserDescriptor<C, ArtifactImpl<*, *, *, *, *, *>> {
    return ParserDescriptor.of(ArtifactParser(), ArtifactImpl::class.java)
}
