package net.voxelpi.voxcloud.controller.command.command.artifact

import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import net.voxelpi.event.annotation.Subscribe
import net.voxelpi.voxcloud.controller.artifact.source.local.LocalArtifactSource
import net.voxelpi.voxcloud.controller.artifact.source.local.LocalArtifactVersion
import net.voxelpi.voxcloud.controller.command.CommandsRegistrationEvent
import org.incendo.cloud.kotlin.extension.buildAndRegister
import org.incendo.cloud.kotlin.extension.suggestionProvider
import org.incendo.cloud.parser.standard.StringParser
import org.incendo.cloud.suggestion.SuggestionProvider
import kotlin.io.path.name
import kotlin.time.measureTimedValue

class LocalArtifactCommand {

    @OptIn(DelicateCoroutinesApi::class)
    @Subscribe
    fun handle(event: CommandsRegistrationEvent) {
        val controller = event.controller
        val commandManager = event.commandManager

        // Install command for local artifacts.
        commandManager.buildAndRegister("artifact") {
            literal("install")
            literal("local")
            required("artifact", StringParser.stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { _, _ ->
                    controller.artifactService.artifactsWithSource(LocalArtifactSource::class).keys
                }
            }

            required("variant", StringParser.stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactId: String = context["artifact"]
                    val artifact = controller.artifactService.artifactsWithSource(LocalArtifactSource::class)[artifactId]
                        ?: return@blockingStrings emptyList()

                    artifact.data.data.variants.keys
                }
            }
            required("version", StringParser.stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactId: String = context["artifact"]
                    val artifact = controller.artifactService.artifactsWithSource(LocalArtifactSource::class)[artifactId]
                        ?: return@blockingStrings emptyList()

                    val variantId: String = context["variant"]
                    val variant = artifact.data.data.variants[variantId]
                        ?: return@blockingStrings emptyList()

                    variant.versions.keys
                }
            }

            handler { context ->
                val artifactId: String = context["artifact"]
                val artifact = controller.artifactService.artifactsWithSource(LocalArtifactSource::class)[artifactId] ?: run {
                    context.sender().sendMessage("No artifact with the id '$artifactId' exists")
                    return@handler
                }

                val variantId: String = context["variant"]
                val variant = artifact.data.data.variants[variantId] ?: run {
                    context.sender().sendMessage("Unknown variant '$variantId' for artifact $artifactId")
                    return@handler
                }

                val versionId: String = context["version"]
                if (versionId !in variant.versions) {
                    context.sender().sendMessage("Unknown version '$versionId' for variant '$variantId' of artifact $artifactId")
                    return@handler
                }

                val artifactVersion = LocalArtifactVersion(variantId, versionId)

                controller.coroutineScope.launch(Dispatchers.IO) {
                    val (value, duration) = measureTimedValue {
                        artifact.install(artifactVersion).getOrElse {
                            context.sender().sendMessage("Failed to install artifact: ${it.message}")
                            return@launch
                        }
                    }
                    context.sender().sendMessage("Installed artifact ${value.path.name} in $duration")
                }
            }
        }
    }
}
