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

class ArtifactTagParser<C : Any> : ArgumentParser<C, String>, BlockingSuggestionProvider<C> {

    override fun parse(commandContext: CommandContext<C>, commandInput: CommandInput): ArgumentParseResult<String> {
        val artifact = commandContext["artifact"] as ArtifactImpl<*, *, *, *, *, *>

        val input = commandInput.readString()
        if (input !in artifact.tags) {
            return ArgumentParseResult.failure(ControllerArtifactTagParseException(artifact.id, input, commandContext))
        }

        return ArgumentParseResult.success(input)
    }

    override fun suggestions(context: CommandContext<C?>, input: CommandInput): Iterable<Suggestion> {
        val artifact = context["artifact"] as ArtifactImpl<*, *, *, *, *, *>
        return artifact.tags.keys.map(Suggestion::suggestion)
    }

    class ControllerArtifactTagParseException(
        val artifactId: String,
        val input: String,
        context: CommandContext<*>,
    ) : ParserException(
            CloudEntityCategoryParser::class.java,
            context,
            CloudCommandManager.ARGUMENT_PARES_FAILURE_ARTIFACT_TAG,
            CaptionVariable.of("input", input),
            CaptionVariable.of("artifact", artifactId),
        )
}

fun <C : Any> artifactTagParser(): ParserDescriptor<C, String> {
    return ParserDescriptor.of(ArtifactTagParser(), String::class.java)
}
