package net.voxelpi.voxcloud.proxy.command.parser

import net.voxelpi.mclib.api.profile.MinecraftIdentity
import net.voxelpi.voxcloud.proxy.api.player.ProxyCloudPlayer
import net.voxelpi.voxcloud.proxy.command.ProxyCloudCommandService
import org.incendo.cloud.caption.CaptionVariable
import org.incendo.cloud.context.CommandContext
import org.incendo.cloud.context.CommandInput
import org.incendo.cloud.exception.parsing.ParserException
import org.incendo.cloud.parser.ArgumentParseResult
import org.incendo.cloud.parser.ArgumentParser
import org.incendo.cloud.parser.ParserDescriptor
import org.incendo.cloud.suggestion.BlockingSuggestionProvider
import org.incendo.cloud.suggestion.Suggestion

class ProxyCloudPlayerParser<C> : ArgumentParser<C, ProxyCloudPlayer>, BlockingSuggestionProvider<C> {

    override fun parse(
        commandContext: CommandContext<C & Any>,
        commandInput: CommandInput,
    ): ArgumentParseResult<ProxyCloudPlayer> {
        val tether = commandContext[ProxyCloudCommandService.PROXY_TETHER_KEY]

        val input = commandInput.readString()
        val player = tether.proxy.playerService.player(input)
            ?: return ArgumentParseResult.failure(PlayerParseException(input, commandContext))

        return ArgumentParseResult.success(player)
    }

    override fun suggestions(context: CommandContext<C?>, input: CommandInput): Iterable<Suggestion> {
        val tether = context[ProxyCloudCommandService.PROXY_TETHER_KEY]
        return tether.proxy.playerService.playerIdentities().map(MinecraftIdentity::username).map(Suggestion::suggestion)
    }

    class PlayerParseException(
        val input: String,
        context: CommandContext<*>,
    ) : ParserException(
            ProxyCloudPlayerParser::class.java,
            context,
            ProxyCloudCommandService.ARGUMENT_PARES_FAILURE_CLOUD_PROXY_PLAYER,
            CaptionVariable.of("input", input),
        )
}

fun <C> proxyCloudPlayerParser(): ParserDescriptor<C, ProxyCloudPlayer> {
    return ParserDescriptor.of(ProxyCloudPlayerParser(), ProxyCloudPlayer::class.java)
}
