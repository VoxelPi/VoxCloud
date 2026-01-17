package net.voxelpi.voxcloud.controller.command.parser

import io.leangen.geantyref.TypeToken
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactSource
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
import kotlin.reflect.KClass
import kotlin.reflect.KType
import kotlin.reflect.jvm.javaType
import kotlin.reflect.typeOf

class TypedArtifactParser<C : Any, A : ArtifactImpl<*, *, *, *, *, *>>(
    val artifactType: KType,
) : ArgumentParser<C, A>, BlockingSuggestionProvider<C> {

    override fun parse(commandContext: CommandContext<C>, commandInput: CommandInput): ArgumentParseResult<A> {
        val artifactService = commandContext[CloudCommandManager.ARTIFACT_SERVICE_KEY]

        val input = commandInput.readString()

        val artifact = artifactService.artifactsWithType<A>(artifactType)[input]
            ?: return ArgumentParseResult.failure(ControllerTypedArtifactParseException(input, sourceName() ?: "?", commandContext))

        return ArgumentParseResult.success(artifact)
    }

    override fun suggestions(context: CommandContext<C?>, input: CommandInput): Iterable<Suggestion> {
        val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
        return artifactService.artifactsWithType<A>(artifactType).keys.map(Suggestion::suggestion)
    }

    class ControllerTypedArtifactParseException(
        val input: String,
        val sourceName: String,
        context: CommandContext<*>,
    ) : ParserException(
            CloudEntityCategoryParser::class.java,
            context,
            CloudCommandManager.ARGUMENT_PARES_FAILURE_TYPED_ARTIFACT,
            CaptionVariable.of("input", input),
            CaptionVariable.of("type", sourceName),
        )

    @Suppress("UNCHECKED_CAST")
    private fun sourceName(): String? {
        val sourceType = artifactType.arguments[4].type ?: return null
        val sourceClass = sourceType.classifier as? KClass<ArtifactSource<*, *, *, *, *>> ?: return null
        sourceClass.objectInstance?.let { return it.id }
        return sourceClass.simpleName
    }
}

inline fun <C : Any, reified A : ArtifactImpl<*, *, *, *, *, *>> typedArtifactParser(): ParserDescriptor<C, A> {
    val type = typeOf<A>()

    @Suppress("UNCHECKED_CAST")
    val typeToken = TypeToken.get(type.javaType) as TypeToken<A>

    return ParserDescriptor.of(TypedArtifactParser<C, A>(type), typeToken)
}
