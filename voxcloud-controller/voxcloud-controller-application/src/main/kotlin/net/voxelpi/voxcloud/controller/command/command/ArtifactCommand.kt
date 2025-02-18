package net.voxelpi.voxcloud.controller.command.command

import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import net.voxelpi.event.annotation.Subscribe
import net.voxelpi.voxcloud.controller.api.artifact.Artifact
import net.voxelpi.voxcloud.controller.command.CommandsRegistrationEvent
import org.incendo.cloud.kotlin.extension.buildAndRegister
import org.incendo.cloud.kotlin.extension.suggestionProvider
import org.incendo.cloud.parser.standard.StringParser
import org.incendo.cloud.suggestion.SuggestionProvider

class ArtifactCommand {

    @OptIn(DelicateCoroutinesApi::class)
    @Subscribe
    fun handle(event: CommandsRegistrationEvent) {
        val controller = event.controller
        val commandManager = event.commandManager

        commandManager.buildAndRegister("artifact") {
            literal("fetch")

            required("artifact", StringParser.stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, input ->
                    return@blockingStrings controller.artifactService.artifacts().map(Artifact<*>::id)
                }
            }

            handler { context ->
                val artifactId: String = context["artifact"]
                val artifact = controller.artifactService.artifact(artifactId) ?: run {
                    context.sender().sendMessage("No artifact with the id '$artifactId' exists")
                    return@handler
                }

                controller.coroutineScope.launch(Dispatchers.IO) {
                    artifact.fetch()
                    context.sender().sendMessage("Fetched artifact ${artifact.id}")
                }
            }
        }

        commandManager.buildAndRegister("artifact") {
            literal("install")

            required("artifact", StringParser.stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, input ->
                    return@blockingStrings controller.artifactService.artifacts().map(Artifact<*>::id)
                }
            }

            required("version", StringParser.stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, input ->
                    val artifactId: String = context["artifact"]
                    return@blockingStrings (controller.artifactService.artifact(artifactId)?.availableVersions() ?: emptyList<String>()).reversed()
                }
            }

            flag("experimental", aliases = arrayOf("e"))

            handler { context ->
                val artifactId: String = context["artifact"]
                val artifact = controller.artifactService.artifact(artifactId) ?: run {
                    context.sender().sendMessage("No artifact with the id '$artifactId' exists")
                    return@handler
                }

                val version: String = context["version"]
                val experimental: Boolean = context.flags().isPresent("experimental")

                controller.coroutineScope.launch(Dispatchers.IO) {
                    artifact.installVariant(version, experimental)
                    context.sender().sendMessage("Installed artifact '${artifact.id}' version $version")
                }
            }
        }
    }
}
